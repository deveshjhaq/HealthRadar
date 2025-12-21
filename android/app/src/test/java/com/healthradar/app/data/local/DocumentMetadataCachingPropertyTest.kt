package com.healthradar.app.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.healthradar.app.data.local.entity.DocumentEntity
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.*
import io.kotest.property.checkAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Feature: healthradar-android-app, Property 75: Document metadata caching
 * Validates: Requirements 16.3
 * 
 * Property-based tests for document metadata caching functionality.
 * Tests that medical records metadata viewed while online are properly cached locally.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class DocumentMetadataCachingPropertyTest : StringSpec({

    lateinit var database: HealthRadarDatabase
    lateinit var context: Context

    beforeTest {
        context = ApplicationProvider.getApplicationContext()
        // Create in-memory database for testing
        database = Room.inMemoryDatabaseBuilder(
            context,
            HealthRadarDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    afterTest {
        database.close()
    }

    // Custom generators for document data
    fun arbDocumentId() = Arb.stringPattern("[a-f0-9]{24}")
    fun arbUserId() = Arb.stringPattern("user_[a-f0-9]{20}")
    fun arbDocType() = Arb.of("prescription", "report", "document")
    fun arbFileUrl() = Arb.stringPattern("https://[a-z]+\\.cloudinary\\.com/[a-z0-9/]+\\.(jpg|png|pdf)")
    fun arbFileName() = Arb.stringPattern("[a-zA-Z0-9_-]{5,30}\\.(jpg|png|pdf|doc)")
    fun arbFileSize() = Arb.long(1024L..10485760L) // 1KB to 10MB
    fun arbTimestamp() = Arb.stringPattern("202[3-5]-[0-1][0-9]-[0-3][0-9]T[0-2][0-9]:[0-5][0-9]:[0-5][0-9]Z")

    fun arbDocumentEntity() = arbitrary {
        DocumentEntity(
            id = arbDocumentId().bind(),
            userId = arbUserId().bind(),
            docType = arbDocType().bind(),
            fileUrl = arbFileUrl().bind(),
            fileName = arbFileName().bind(),
            fileSize = arbFileSize().bind(),
            uploadedAt = arbTimestamp().bind()
        )
    }

    "Property 75: Document metadata caching - any document metadata inserted should be retrievable" {
        checkAll(100, arbDocumentEntity()) { document ->
            runBlocking {
                // Insert document metadata (simulating caching)
                database.documentDao().insertDocument(document)
                
                // Retrieve document metadata
                val cached = database.documentDao().getDocumentById(document.id).first()
                
                // Document metadata should be cached correctly
                cached shouldBe document
            }
        }
    }

    "Property 75: Document metadata caching - multiple documents for same user should all be cached" {
        checkAll(100, arbUserId(), Arb.list(arbDocumentEntity(), 1..15)) { userId, documents ->
            runBlocking {
                // Update all documents to have the same userId
                val userDocuments = documents.mapIndexed { index, doc ->
                    doc.copy(
                        id = "doc_${userId}_$index",
                        userId = userId
                    )
                }
                
                // Insert all documents
                database.documentDao().insertDocuments(userDocuments)
                
                // Retrieve all documents for user
                val cached = database.documentDao().getDocumentsByUserId(userId).first()
                
                // All documents should be cached
                cached.size shouldBe userDocuments.size
                cached.map { it.id }.toSet() shouldBe userDocuments.map { it.id }.toSet()
            }
        }
    }

    "Property 75: Document metadata caching - documents should be sorted by upload date descending" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                // Create documents with different upload dates
                val documents = listOf(
                    DocumentEntity(
                        id = "doc1", userId = userId, docType = "prescription",
                        fileUrl = "https://cloudinary.com/file1.pdf", fileName = "prescription1.pdf",
                        fileSize = 102400L, uploadedAt = "2024-01-15T10:00:00Z"
                    ),
                    DocumentEntity(
                        id = "doc2", userId = userId, docType = "report",
                        fileUrl = "https://cloudinary.com/file2.pdf", fileName = "report1.pdf",
                        fileSize = 204800L, uploadedAt = "2024-03-20T14:00:00Z"
                    ),
                    DocumentEntity(
                        id = "doc3", userId = userId, docType = "document",
                        fileUrl = "https://cloudinary.com/file3.pdf", fileName = "document1.pdf",
                        fileSize = 153600L, uploadedAt = "2024-02-10T09:00:00Z"
                    )
                )
                
                // Insert documents
                database.documentDao().insertDocuments(documents)
                
                // Retrieve documents
                val cached = database.documentDao().getDocumentsByUserId(userId).first()
                
                // Should be sorted by upload date descending (most recent first)
                cached.map { it.uploadedAt } shouldBe listOf(
                    "2024-03-20T14:00:00Z",
                    "2024-02-10T09:00:00Z",
                    "2024-01-15T10:00:00Z"
                )
            }
        }
    }

    "Property 75: Document metadata caching - updating cached document should persist changes" {
        checkAll(100, arbDocumentEntity(), arbFileSize()) { document, newSize ->
            runBlocking {
                // Insert original document
                database.documentDao().insertDocument(document)
                
                // Update document file size
                val updated = document.copy(fileSize = newSize)
                database.documentDao().updateDocument(updated)
                
                // Retrieve updated document
                val cached = database.documentDao().getDocumentById(document.id).first()
                
                // File size should be updated
                cached?.fileSize shouldBe newSize
                cached?.id shouldBe document.id
            }
        }
    }

    "Property 75: Document metadata caching - deleting cached document should remove it" {
        checkAll(100, arbDocumentEntity()) { document ->
            runBlocking {
                // Insert document
                database.documentDao().insertDocument(document)
                
                // Verify it exists
                val beforeDelete = database.documentDao().getDocumentById(document.id).first()
                beforeDelete shouldBe document
                
                // Delete document
                database.documentDao().deleteDocument(document.id)
                
                // Should no longer exist
                val afterDelete = database.documentDao().getDocumentById(document.id).first()
                afterDelete shouldBe null
            }
        }
    }

    "Property 75: Document metadata caching - inserting duplicate document should replace existing" {
        checkAll(100, arbDocumentEntity(), arbFileSize()) { document, newSize ->
            runBlocking {
                // Insert original document
                database.documentDao().insertDocument(document)
                
                // Insert same document with different size (should replace)
                val updated = document.copy(fileSize = newSize)
                database.documentDao().insertDocument(updated)
                
                // Should have the new size
                val cached = database.documentDao().getDocumentById(document.id).first()
                cached?.fileSize shouldBe newSize
                
                // Should only have one document with this ID
                val allForUser = database.documentDao().getDocumentsByUserId(document.userId).first()
                allForUser.count { it.id == document.id } shouldBe 1
            }
        }
    }

    "Property 75: Document metadata caching - clearing all documents should empty cache" {
        checkAll(100, Arb.list(arbDocumentEntity(), 1..20)) { documents ->
            runBlocking {
                // Insert multiple documents
                database.documentDao().insertDocuments(documents)
                
                // Clear all
                database.documentDao().deleteAllDocuments()
                
                // All should be gone
                for (document in documents) {
                    val cached = database.documentDao().getDocumentById(document.id).first()
                    cached shouldBe null
                }
            }
        }
    }

    "Property 75: Document metadata caching - documents with all doc types should be cached" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                val docTypes = listOf("prescription", "report", "document")
                val documents = docTypes.mapIndexed { index, docType ->
                    DocumentEntity(
                        id = "doc_$docType", userId = userId, docType = docType,
                        fileUrl = "https://cloudinary.com/file$index.pdf",
                        fileName = "$docType$index.pdf", fileSize = 102400L + (index * 10000L),
                        uploadedAt = "2024-01-${15 + index}T10:00:00Z"
                    )
                }
                
                // Insert all
                database.documentDao().insertDocuments(documents)
                
                // All should be cached
                val cached = database.documentDao().getDocumentsByUserId(userId).first()
                cached.size shouldBe docTypes.size
                cached.map { it.docType }.toSet() shouldBe docTypes.toSet()
            }
        }
    }

    "Property 75: Document metadata caching - documents with various file types should be cached" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                val documents = listOf(
                    DocumentEntity(
                        id = "doc_jpg", userId = userId, docType = "prescription",
                        fileUrl = "https://cloudinary.com/file.jpg", fileName = "scan.jpg",
                        fileSize = 512000L, uploadedAt = "2024-01-15T10:00:00Z"
                    ),
                    DocumentEntity(
                        id = "doc_png", userId = userId, docType = "report",
                        fileUrl = "https://cloudinary.com/file.png", fileName = "report.png",
                        fileSize = 768000L, uploadedAt = "2024-01-16T10:00:00Z"
                    ),
                    DocumentEntity(
                        id = "doc_pdf", userId = userId, docType = "document",
                        fileUrl = "https://cloudinary.com/file.pdf", fileName = "document.pdf",
                        fileSize = 1024000L, uploadedAt = "2024-01-17T10:00:00Z"
                    ),
                    DocumentEntity(
                        id = "doc_doc", userId = userId, docType = "document",
                        fileUrl = "https://cloudinary.com/file.doc", fileName = "notes.doc",
                        fileSize = 256000L, uploadedAt = "2024-01-18T10:00:00Z"
                    )
                )
                
                // Insert all
                database.documentDao().insertDocuments(documents)
                
                // All should be cached
                val cached = database.documentDao().getDocumentsByUserId(userId).first()
                cached.size shouldBe 4
                cached.map { it.fileName.substringAfterLast('.') }.toSet() shouldBe setOf("jpg", "png", "pdf", "doc")
            }
        }
    }

    "Property 75: Document metadata caching - documents with various file sizes should be cached" {
        checkAll(100, arbUserId()) { userId ->
            runBlocking {
                // Create documents with different file sizes
                val documents = listOf(
                    DocumentEntity(
                        id = "doc_small", userId = userId, docType = "prescription",
                        fileUrl = "https://cloudinary.com/small.pdf", fileName = "small.pdf",
                        fileSize = 1024L, uploadedAt = "2024-01-15T10:00:00Z" // 1KB
                    ),
                    DocumentEntity(
                        id = "doc_medium", userId = userId, docType = "report",
                        fileUrl = "https://cloudinary.com/medium.pdf", fileName = "medium.pdf",
                        fileSize = 1048576L, uploadedAt = "2024-01-16T10:00:00Z" // 1MB
                    ),
                    DocumentEntity(
                        id = "doc_large", userId = userId, docType = "document",
                        fileUrl = "https://cloudinary.com/large.pdf", fileName = "large.pdf",
                        fileSize = 10485760L, uploadedAt = "2024-01-17T10:00:00Z" // 10MB
                    )
                )
                
                // Insert all
                database.documentDao().insertDocuments(documents)
                
                // All should be cached with correct sizes
                val cached = database.documentDao().getDocumentsByUserId(userId).first()
                cached.size shouldBe 3
                
                val small = cached.find { it.id == "doc_small" }
                small?.fileSize shouldBe 1024L
                
                val medium = cached.find { it.id == "doc_medium" }
                medium?.fileSize shouldBe 1048576L
                
                val large = cached.find { it.id == "doc_large" }
                large?.fileSize shouldBe 10485760L
            }
        }
    }

    "Property 75: Document metadata caching - file URLs should be preserved exactly" {
        checkAll(100, arbDocumentEntity()) { document ->
            runBlocking {
                // Insert document
                database.documentDao().insertDocument(document)
                
                // Retrieve document
                val cached = database.documentDao().getDocumentById(document.id).first()
                
                // File URL should be preserved exactly
                cached?.fileUrl shouldBe document.fileUrl
                cached?.fileName shouldBe document.fileName
            }
        }
    }

    "Property 75: Document metadata caching - metadata fields should all be preserved" {
        checkAll(100, arbDocumentEntity()) { document ->
            runBlocking {
                // Insert document
                database.documentDao().insertDocument(document)
                
                // Retrieve document
                val cached = database.documentDao().getDocumentById(document.id).first()
                
                // All metadata fields should be preserved
                cached?.id shouldBe document.id
                cached?.userId shouldBe document.userId
                cached?.docType shouldBe document.docType
                cached?.fileUrl shouldBe document.fileUrl
                cached?.fileName shouldBe document.fileName
                cached?.fileSize shouldBe document.fileSize
                cached?.uploadedAt shouldBe document.uploadedAt
            }
        }
    }
})
