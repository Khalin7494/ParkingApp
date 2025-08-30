sqlplus / as sysdba
ALTER SESSION SET CONTAINER = name_of_database;

/* 
CONNECT - eine Role -> CREATE SESSION
RESOURCE - eine Role -> CREATE TABLE, 
                        CREATE SEQUENCE, 
                        CREATE PROCEDURE, 
                        CREATE TRIGGER,
                        CREATE TYPE, 
                        CREATE OPERATOR, CREATE INDEXTYPE
Wer Tabele erzeugt, der Tabelle besitzt.
Wer Tabelle besitzt, kann alles: ALTER TABLE, DROP TABLE, INSERT INTO, UPDATE, DELETE

*/

CREATE USER name_of_your_user IDENTIFIED BY "write_a_your_password";
GRANT CONNECT, RESOURCE TO name_of_your_user;
ALTER USER name_of_your_user DEFAULT TABLESPACE users;
ALTER USER name_of_your_user QUOTA UNLIMITED ON users;

/* DEFAULT TABLESPACE -  sodass user tables eryeugen kann. Alle Tabellen sind in Tablespace gespeichert
   QUOTA UNLIMITED -  keine Begränzungen an Größe der Tabellen */

--einloggen mit Ihrem username

sqlplus name_of_your_user/"write_a_your_password"@localhost:1521/name_of_database

-- oder sqlplus name_of_your_user/"write_a_your_password"@localhost/name_of_database