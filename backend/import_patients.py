import asyncio
import os
import uuid
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path
from datetime import datetime

# Environment setup
ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

# Data from your SQL dump (Converted to Python format)
# Note: NULL replaced with None
patients_data = [
    (1, 'Yashraj singh', 'yash20737@gmail.com', '9060906681', '$2y$10$HDeHla7k5Tjg.O2odZRuCuLh96An4Q8tyCNd8n0xGPTmNLfddgYjy', None, None, None, None, None, 1, 0),
    (2, 'Sourav ', 'souravb160063me@gmail.com', '8436486362', '$2y$10$agUYxV4eL1zhoiJRLdFm5u0kqhK2x3RIGcyOEJaq02jRXZSwh5dJC', None, 'O+', None, None, None, 1, 0),
    (3, 'Nibha Kumari', 'nibhashahu09@gmail.com', '9113495393', '$2y$10$yHbCMzXX/Rlce7G0uFtop..uyITguea3O9LL8gnGGyNUUpVY8klwG', None, None, None, None, None, 1, 0),
    (5, 'Sintu Kumar', 'sintukumar763161@gmail.com', '9142311718', '$2y$10$QXQdhfghBrhJ7z2vbaHv9.3F88DHuog.6bVaTNCZOmZ0kL5S0gTI6', None, None, 6, 56, None, 1, 0),
    (6, 'Rohan kumar', 'rohanraj7520@gmail.com', '8521432618', '$2y$10$Ttgx34/ZcXWLlAPA3rp1p.cmZWtKFJkLZfqaf5V/TMxbA/w9R/Uku', None, None, None, None, None, 1, 0),
    (7, 'Hariom Singh', None, '9661424643', '$2y$10$6yJHhUB6Afl/Kc.c8TVz4.wgXxq8qqLKzRjLYm0VFegPCcpp4UpPK', None, None, None, None, None, 1, 0),
    (8, 'Lakshmi mishra', 'lakshmimishra7654@gmail.com', '9102738852', '$2y$10$J2MYyOIBP2RK7.1NmcwHt.O2wDwvH0KZDHNFDjC9DVxhl6S6Vsb/e', None, None, None, None, None, 1, 0),
    (9, 'ROHIT SINGH', 'singhrohitsingh1213@7001', '7061320562', '$2y$10$Vn7VANnpt5oYue8bIIEbFespGIJbMy9j/eYZWqm0OLLdX2oKRsXqe', None, None, None, None, None, 1, 0),
    (10, 'Gopish kumar', 'gopishkumar6@gmail.com', '6200507716', '$2y$10$qSDhIC0/XQQUBBIUznQBHuTmERXfGvQdoW/2B1KBYnQSUUIvW63au', '621850473747', None, 162, 51, None, 1, 0),
    (14, 'Dhiraj Kumar Singh', 'dhirajkumarsingh200901@gmail.com', '9102970796', '$2y$10$z4G64fBBzBJiPC7gAvMOBedT.t79PZSSPJlvixGO538PK7DawLBlu', None, None, None, None, None, 1, 0),
    (15, 'Rohit', None, '7766803578', '$2y$10$chDr5wYg0LsLAl18CficmeMGGTJ.B5mIDX0A6IetQ0jJKNy1/R/W2', None, 'B+', 0, 49, None, 1, 0),
    (18, 'Vivek kumar', 'vivekk9262@gmail.com', '9262855610', '$2y$10$r8oKqliU5asA.kxe1tvG/Oopb3kVo/0b3GBbWEF7qnjKVYPMA3OdC', None, 'O+', 170, 60, None, 1, 0),
    (19, 'Purna shri', 'purnashri884@gmail.com', '8092074354', '$2y$10$QeP.JsswCA6j7VjtUflf5uzQ7yqODkQPBppVPP92m7Ab8TfiM195a', None, None, None, None, None, 1, 0),
    (20, 'Guriya kumari ', 'guriyakumari62475@gmail.com', '8409567483', '$2y$10$8xtH8AnMoRrIr.19aITWfeYUgLYnJ7WFoKnUBcHZJpb5kiWNYvfXy', '620932269891', 'A+', 4, 40, None, 1, 0),
    (21, 'Pallavi kumari', 'arvindk66329@gmail.com', '9060297450', '$2y$10$xCTgtwSq/.HkJUId9JnXiOz8i6/FXB/R6oj3PMpcLf5Zceb56xOy2', '456983795835', 'B+', 152, 41, None, 1, 0),
    (30, 'YASH Krishna', 'yashkrishna82@gmail.com', '9341097388', '$2y$10$zLV8YQM7Rymy2av8cVpLzuYtZzU37nCiydX9fAGkjrFNv8smdVBWu', '658131654993', 'A+', 163, 58, None, 1, 0),
    (32, 'Md Altmash', 'mdaltmash79031@gmail.com', '7903125969', '$2y$10$xyHRLgkUHP5Gm4D0ckN/XOjZu7XZzOysAp3ydv..m4OIvnR0mXxS6', '508029487075', 'A+', 165, 50, None, 1, 0),
    (34, 'SITANSHU KUMAR', 'ursitanshu@gmail.com', '6202588497', '$2y$10$.TJBG0nOmZIF.46ZRb2zJOmGqezqZEInFSqrUarpx1yKIGK5Xg3IW', '972378024419', 'B+', 163, 59, None, 1, 0),
    (35, 'Rupesh kumar Jha', 'shrxme2122@gmail.com', '9341364918', '$2y$10$LfI5PwtPIbBwoQm8Z7g22eubvzAXQxphyUn2oi1YnQFRgpns2Z7UC', None, None, None, None, None, 1, 0),
    (36, 'Ayush kumar', '994295ayush@gmail.com', '9942951566', '$2y$10$X98YWCbUNQMlNS.D2cAtue9R/f.8TVKUfbnTIli26bQzLUqBfSNDG', None, None, None, None, None, 1, 0),
    (37, 'Satyam kumar', 'kumarsatyam2601@gmail.com', '6207439281', '$2y$10$wR7CaN/dL4yEoTnvZBGKbuQKjzQcyfEk1CSBH3dsFsTT.XFiZU8be', None, None, None, None, None, 1, 0),
    (39, 'SAMIT KUMAR', 'samitkumarkumar12345@gmail.com', '8092060994', '$2y$10$6avcJHohi0XtX5JtsP9TG.uAhvlQeqAAg6OIkoMDoHP7CjBi1j0US', '283344801952', None, None, None, None, 1, 0),
    (41, 'Milky', 'milkyk341@gmail.com', '8210818415', '$2y$10$/.OK.os4NFFoN.GvmlqHXukoeOM3ClN9mVtvixjgNNfokCqwgZmoS', None, None, None, None, None, 1, 0),
    (42, 'Arya kumari ', 'aryaku8482@gmail.com', '9608146951', '$2y$10$Izo6fxc9n1nbJdKVLAUwKO1Y.x5FCD8qRBHAAiQfxcJcDdz1egg66', None, None, None, None, None, 1, 0),
    (44, 'Raushan gupta', 'rg323582@gamil.com', '7858000451', '$2y$10$2zlsCfsupyO0xeTIfrxu5eaLTMWJSFfugQGdzEeFYpmnu./PkAy2O', '537702726118', None, 167, 53, 'Better', 1, 0),
    (46, 'Devesh Kumar Jha', 'deveshkumarjha10@gmail.com', '9470842649', '$2y$10$jwai3bK76SumaN7Tq3ONp.H2AI9JAK.5FBHj01DkzVIHIzLd63iQ2', '915364138097', 'A+', None, None, None, 1, 1),
    (47, 'Aman Kumar ', 'amanraj6201410@gmail.com', '9570571530', '$2y$10$...VxsTsKJoEdcI4.11uV.dqLYwqScTuwiZj9F5bv/GjlzNzftXfq', None, None, None, None, None, 1, 0),
    (49, 'Nishant Kumar ', 'kumarnishant5112008@gmail.com', '7632823837', '$2y$10$Ej3rqjN.5R/U1eu7knUdmeDJ8nBTs1XcVsANd5HHvyR6CKJ4pNq7S', None, None, None, None, None, 1, 0),
    (50, 'Yishupal kumar', 'kumaryishu70@gmail.com', '9142879682', '$2y$10$jUcMJSxnhThptgLjOk5UvuTzPQ8nnc2rbea5ety5na3Be3vlZeecu', ' ', None, None, None, None, 1, 0),
    (51, 'Ravi Raj ', 'rraj852129@gmail.com', '9798007567', '$2y$10$8T1PcJJ/VM7vJEmczkSpSuj9qWe/0nWH.WrReBx1JkOULxW2syzvq', None, None, 172, None, None, 1, 0),
    (53, 'Nishad Raj', 'nishad212raj@gmail.com', '7654328212', '$2y$10$ELh2IVTFu5Psdtad1ftYP.e4hWmrwI1x4NDVTHLaKypZbTCz9xKDy', None, None, None, None, None, 1, 0),
    (54, 'Shiv kumar', 'shiv92312@gmail.com', '9279985365', '$2y$10$37lbggX/aAqs.fN0ynQvoepIcytmPddKfenVlzUln0ssUG3838c1m', '852944784248', None, 165, None, None, 1, 0),
    (55, 'Ritampyare', 'kumarritam97@gmail.com', '7079660363', '$2y$10$3b.nGelQLaVPk3nlP5QoUe.vyf51rwje0nu2AnxA7VgnXqUgvfb8y', None, None, None, None, None, 1, 0),
    (56, 'Nikhil', 'nk8246315@gmail.com', '7319675153', '$2y$10$b.0/JU3OLO8hpmyfkxrvfeHUkLiIqPHlfMWo8GHAGknB6m5tUj9bi', '991348531661', 'AB+', 158, 51, 'Sadar Saharsa', 1, 0),
    (58, 'Nikki Kumari ', 'nikki852201@gmail.com', '8102025620', '$2y$10$OdSIGZzizAe5g8tbXjsSxODBHpYAr522YY10gjhy0Oy2D7cbEYC9K', None, None, None, None, None, 1, 0),
    (59, 'Ramrupesh Kumar', 'ramrupeshkumar97@gmail.com', '9263468208', '$2y$10$1BkYaCjwoDmOiQaMKDWaSeCGBAsecoxOC.77tGScI1rD6zkBvIUj', None, None, None, 50, None, 1, 0),
    (62, 'Khushi Kumari ', 'khushikumari7082005@gmail.com', '7488058401', '$2y$10$vToo5HoRCnqLnMraRj0SF.lJQ9/hrXhchAD4.rPvFlNNmnmOus.NC', None, None, None, None, None, 1, 0),
    (64, 'Priti', 'pritihkumari2006@gmail.com', '7061383314', '$2y$10$rsfCNJjQmYxTrcwIhZIOiOzfODY6MsCn7Uq2TQPmDYLQhDDXC7QES', None, None, None, None, None, 1, 0),
    (67, 'Ritesh kumar', 'riteshxpro9090@gmail.com', '9162681424', '$2y$10$Xwi7ptPN6.Stwnb3Pl2WDeu7UtNY78AzGoTEgBucN47D2x3ShBN8G', None, None, None, None, None, 1, 0),
    (69, 'Manish Kumar Bharti', 'manishmandal92206@gmail.com', '6299218320', '$2y$10$MyQBuAl3F2/XKLd6425Py.aWB6k8AahAvOY4eAxmNM.dkGYfLepOm', None, None, None, 50, None, 1, 0),
    (71, 'Ujjwal kant', 'ujjwal.2149@gmail.com', '8978007807', '$2y$10$pj.S0EaLK0BGvfz3nT9EqOdyhR7RPK/UrcMpiWJtNU9LXUVEHnKAi', None, 'O+', None, None, None, 1, 0),
    (72, 'Priyadarshan', 'lyaindia72@gmail.com', '8002340952', '$2y$10$t.ReAx.QBxPk6.NS2DLZLu/KjIAQWgGjwJy4YY9Q7qsHmZM7y5MuS', None, 'B+', 171, 58, None, 1, 0),
    (73, 'Nishant sharma ', 'nishantsharma62000@gmail.com', '6200083011', '$2y$10$18o8hn8J2ZBVE4HSMw41/uzn967GqFlm37wf5w9O1mf7xzqikspzW', '226047472444', None, 169, 54, None, 1, 0),
    (75, 'PRIYAM KUMAR', 'roypriyam703@gmail.com', '9905643872', '$2y$10$CQt35gXg9n41c8mmG9eXP.4hecggTTD0zdEFZtbmt22mig3EeRCry', None, None, None, None, None, 1, 0),
    (76, 'Alok Kumar', 'alokkr9312910@gmail.com', '9798713645', '$2y$10$F6ywBuux6OwLq8pDYOW.eee2OzeBUnHvA9mUIZogwBRZqrBnpTBEy', None, None, None, None, None, 1, 0),
    (77, 'Sujit kumar', 'psujit7979@gmail.com', '8637855792', '$2y$10$eHKlJmCmr.XEiMCVLyCBNeQmSY/DJRRgV3vvI3ayJp8IhCjE0NupO', None, 'B+', 152, 62, None, 1, 0),
    (79, 'Priyanshu sekhar ', 'sekharpriyanahu@gmail.com', '7762816614', '$2y$10$cH52e8jCjjS5JgpOoU.JfevNoiW/pIIEBWoie2twwsbU1GalG4drC', None, 'B+', 165, 48, None, 1, 0),
    (80, 'Piyush kumar', 'kpiyush48238@gmail.com', '8210025031', '$2y$10$tbrbX1/S9yBsSb4Cfy2ZUuDpJSFkDhVzMfefosDlZjQL/28YXOcKa', None, None, None, None, None, 1, 0),
    (83, 'MD Abusad', 'md6595768@gmail.com', '6200127571', '$2y$10$iFhgjL1VPTKoOBpsPibpguQIWHCVe8syGZaFmwyliNBJtTNqyGPii', None, 'B+', None, 54, None, 1, 0),
    (88, 'Aashish kumar gupta', 'aashish9097411542@gmail.com', '9234609621', '$2y$10$Jvw0gZSQmAtYXzzvdwAqUukWoKxcQwxcA5QIR74rdhfcA6Leo9kZG', None, 'B+', 165, 55, None, 1, 0),
    (89, 'Aryan Raj', 'aryanraj02051@gmail.com', '7292995714', '$2y$10$ZDR1Eq6lwRT.nBDXeMkvxOhOd6o0W/.WJsgER3ch78GSPSYJ7k3n6', None, None, None, 50, None, 1, 0),
    (90, 'Ayush kumar', 'kumarayush74158@gmail.com', '7061171126', '$2y$10$QbK4bXEGv7mdSdieC4n1SuKNKJiXWY3/3ouJiQmDtq0ILGHprV1wi', None, 'B+', None, None, None, 1, 0),
    (91, 'Saurav kumar', 'sauravkumar86511@gmail.com', '8651788653', '$2y$10$xQGLSv8BZHS3sECOYr8ySem/iILWY287RwVH60y391URRRTx1B52O', None, None, None, None, None, 1, 0),
    (92, 'Manjeet Kumar', 'manjeetkum123321@gmail.com', '9470671891', '$2y$10$SS7CIEqAJhn6xmDf8Q1DU.P5upNt5.5tvowYKPgKoHapfKvqveymK', None, None, None, None, None, 1, 0),
    (93, 'Ashutosh Poddar', 'ashutoshpoddar420@gmail.com', '6201979279', '$2y$10$hP6vEWa53ED.zV6AlYVdy.hHcAm1Xxr/ldmyAkZEWfCmvvBlyIJKW', '754010038241', None, 170, 45, None, 1, 0),
    (97, 'Chandan kumar', '851132chandank@gmail.com', '6203784379', '$2y$10$cxdaeGms7n9CAEjY.K/cROqU5I3JPD/uEtsZM2YmHrEUvLkUK0r1y', '893545012350', 'O+', 168, 34, None, 1, 0),
    (98, 'Kailash kumar yadav', 'Kailashkrishna04@gmail.com', '7779992703', '$2y$10$o3RRPSJ2p06ZLui8eOC7w.8tCDmBnbs4yLaB.ypWfVjvM6.lIHu8C', None, None, 162, 45, None, 1, 0),
    (101, 'Kundan Kumar ', 'dev079689@gmail.com', '9263258021', '$2y$10$fbC.05vXeS4YQzkSOEHGq.cANpK9TcrTo9dqUBEvcdL2Kd8EK7D9S', None, None, None, None, None, 1, 0)
]

async def import_data():
    try:
        # Connect to MongoDB
        mongo_url = os.environ.get('MONGO_URL', 'mongodb://localhost:27017')
        client = AsyncIOMotorClient(mongo_url)
        db = client[os.environ.get('DB_NAME', 'healthradar')]
        
        print(f"Connected to database: {db.name}")
        
        count = 0
        for p in patients_data:
            # Map SQL fields to MongoDB Schema
            # (id, full_name, email, phone, password, aadhaar, blood_group, height, weight, medical_history, is_phone_verified, is_email_verified)
            
            # Use 'email' if available, otherwise fake one to prevent unique constraint error if multiple NULLs
            email = p[2] if p[2] else f"no_email_{p[0]}@temp.com"
            
            user_doc = {
                "id": str(uuid.uuid4()),  # Generate new UUID for MongoDB
                "email": email,
                "name": p[1],
                "phone": p[3],
                "password": p[4],  # Keeping existing hashed password
                "role": "end_user",
                "blood_group": p[6],
                "height": p[7],
                "weight": p[8],
                "aadhaar": p[5],
                "created_at": datetime.now().isoformat(),
                "phone_verified": bool(p[10]),
                # Store original ID in case needed later
                "legacy_id": p[0] 
            }
            
            # Check if phone already exists to avoid duplicates
            existing = await db.users.find_one({"phone": p[3]})
            if not existing:
                await db.users.insert_one(user_doc)
                count += 1
                print(f"Imported: {p[1]}")
            else:
                print(f"Skipped (Already exists): {p[1]}")
                
        print(f"\n✅ Success! Imported {count} patients into MongoDB.")
        
    except Exception as e:
        print(f"❌ Error: {e}")
    finally:
        client.close()

if __name__ == "__main__":
    asyncio.run(import_data())