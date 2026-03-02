# Fulköpings Bibliotek

1. 
För att bygga projektet behöver man ha Java 21 och Maven installerat på sin dator. 
Källkoden klonas från GitHub-repot och därefter byggs projektet genom att köra kommandot mvn clean package,
vilket genererar en färdig WAR-fil i projektets target-mapp. Denna WAR-fil kan sedan köras i en Apache Tomcat 11-server. 
Alternativt kan projektet byggas och köras med Docker genom att använda den medföljande Dockerfilen för att skapa en containerimage, 
som sedan kan startas för att köra applikationen tillsammans med en MySQL-databas.
En Java-baserad webbapplikation för Fulköpings bibliotek. Applikationen är byggd med MVC-mönstret och använder Jakarta Servlets, JSP, Hibernate ORM och MySQL.

2. 
https://hub.docker.com/r/alexiuslll/fulkopingslibrary

3. 
## Funktioner

- Sök efter böcker och annat media
- Detaljvy för varje mediaobjekt med tillgänglighetsinfo
- Registrera och logga in med hashade lösenord (BCrypt)
- Låna och återlämna böcker
- Se aktiva lån och lånehistorik
- Adminpanel för att hantera böcker och användare

## Tekniker

- Java 21
- Jakarta Servlet / JSP (Tomcat 11)
- Hibernate ORM 6.6
- MySQL 8
- BCrypt (jBCrypt) för lösenordshashning
- Maven

## Bygga och köra projektet

### Krav

- Java 21+
- Maven
- MySQL 8
- Apache Tomcat 11

### Steg

1. Klona repot:
```bash
   git clone https://github.com/MH-GRIT/webbutveckling-AlexGritA.git
   cd FulkopingsLibrary
```

2. Skapa databasen i MySQL:
```sql
   CREATE DATABASE bibliotek;
   CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'password123';
   GRANT ALL PRIVILEGES ON bibliotek.* TO 'appuser'@'localhost';
   FLUSH PRIVILEGES;
```

3. Importera exempeldata:
```bash
   mysql -u appuser -p bibliotek < bibliotek.sql
```

4. Bygg projektet med Maven:
```bash
   mvn clean package
```

5. Deploya WAR-filen till Tomcat:
   Kopiera `target/FulkopingsLibrary-1.0-SNAPSHOT.war` till Tomcats `webapps/`-mapp och starta Tomcat.

6. Öppna applikationen:
```
   http://localhost:8080/FulkopingsLibrary-1.0-SNAPSHOT
```

## Docker

### Köra med Docker
```bash
docker pull alexiuslll/fulkopingslibrary:latest
docker-compose up
```

### Docker Hub

https://hub.docker.com/r/alexiuslll/fulkopingslibrary

## Deployad applikation

https://fulkopingslibrary-latest-7z0a.onrender.com/

## Testanvändare

### Vanlig användare
- **Användarnamn:** `user1`
- **Lösenord:** `password123`

### Admin
- **Användarnamn:** `elsbieta`
- **Lösenord:** `password123`

> Lösenorden i databasen är hashade med BCrypt.