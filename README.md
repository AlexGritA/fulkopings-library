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
https://genuine-growth-production.up.railway.app/

Testanvändare
Vanlig användare

Användarnamn: testuser
Lösenord: password123

Admin (Elsbieta)

Användarnamn: elsbieta
Lösenord: password123