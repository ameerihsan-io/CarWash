CAR WASH & DETAILING BAY SCHEDULER - HOW TO RUN
1. Install MySQL and run schema.sql (mysql -u root -p < schema.sql)
2. Download MySQL Connector/J (mysql-connector-j-x.x.x.jar) from dev.mysql.com/downloads/connector/j
3. Edit the password in DBConnection.java
4. Compile:  javac -cp ".;mysql-connector-j.jar" *.java     (Linux/Mac: use ':' instead of ';')
5. Run:      java  -cp ".;mysql-connector-j.jar" Main
