package com.healthradar.app.data.mapper

import com.healthradar.app.data.remote.dto.ServiceDto
import com.healthradar.app.domain.model.Service

/**
 * Mapper for Service domain model and DTOs
 */
object ServiceMapper {
    
    fun fromDto(dto: ServiceDto): Service {
        return Service(
            id = dto.id,
            providerId = dto.providerId,
            name = dto.name,
            description = dto.description,
            duration = dto.duration ?: 30,
            price = dto.price,
            isActive = dto.isActive
        )
    }
    
    fun toDto(service: Service): ServiceDto {
        return ServiceDto(
            id = service.id,
            providerId = service.providerId,
            name = service.name,
            description = service.description,
            duration = service.duration,
            price = service.price,
            isActive = service.isActive
        )
    }
}

/**
 * Extension function to convert ServiceDto to Service domain model
 */
fun ServiceDto.toDomain(): Service = ServiceMapper.fromDto(this)