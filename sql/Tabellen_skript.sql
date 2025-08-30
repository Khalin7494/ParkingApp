set echo off
cl scr

REM Tabellen löschen, falls sie bereits existieren

DROP TABLE fahrzeug_fahrzeugtyp CASCADE CONSTRAINTS;
DROP TABLE auto CASCADE CONSTRAINTS;
DROP TABLE motorrad CASCADE CONSTRAINTS;
DROP TABLE parkplatz CASCADE CONSTRAINTS;
DROP TABLE administrator CASCADE CONSTRAINTS;
DROP TABLE fahrzeug CASCADE CONSTRAINTS;
DROP TABLE fahrzeugtyp CASCADE CONSTRAINTS;
DROP TABLE etage CASCADE CONSTRAINTS;
DROP TABLE parkhaus CASCADE CONSTRAINTS;



REM Tabelle erstellen

CREATE TABLE parkhaus
(
  parkhaus_id number CONSTRAINT pk_parkhaus PRIMARY KEY
);

CREATE TABLE administrator
(
  admin_id number CONSTRAINT pk_admin PRIMARY KEY,
  parkhaus_id number, 
  name varchar2(20), 
  CONSTRAINT fk_admin FOREIGN KEY (parkhaus_id) REFERENCES parkhaus(parkhaus_id)
);

CREATE TABLE etage
(
  etagenummer varchar2(20),
  parkhaus_id number,
  CONSTRAINT pk_etage PRIMARY KEY (etagenummer, parkhaus_id),
  CONSTRAINT fk_etage FOREIGN KEY (parkhaus_id) REFERENCES parkhaus(parkhaus_id)
);

CREATE TABLE fahrzeug
(
  kfz_kennzeichen varchar2(20) CONSTRAINT pk_fahrzeug PRIMARY KEY
);

CREATE TABLE parkplatz
(
  platznummer number,
  etage_nummer varchar2(20),
  parkhaus_id number,
  ist_parkplatz_frei NUMBER(1),
  kfz_kennzeichen varchar2(20),
  CONSTRAINT pk_platz PRIMARY KEY (platznummer, etage_nummer, parkhaus_id),
  CONSTRAINT fk_platz FOREIGN KEY (etage_nummer, parkhaus_id) REFERENCES etage(etagenummer, parkhaus_id),
  CONSTRAINT fk_fahrzeug FOREIGN KEY (kfz_kennzeichen) REFERENCES fahrzeug(kfz_kennzeichen),
  CONSTRAINT chk_parkplatz_frei CHECK (ist_parkplatz_frei IN (0, 1))
);

CREATE TABLE motorrad
(
  kfz_kennzeichen varchar2(20) CONSTRAINT pk_motorrad PRIMARY KEY,
  CONSTRAINT fk_motorrad FOREIGN KEY (kfz_kennzeichen) REFERENCES fahrzeug(kfz_kennzeichen)
);

CREATE TABLE auto
(
  kfz_kennzeichen varchar2(20) CONSTRAINT pk_auto PRIMARY KEY,
  CONSTRAINT fk_auto FOREIGN KEY (kfz_kennzeichen) REFERENCES fahrzeug(kfz_kennzeichen)
);

CREATE TABLE fahrzeugtyp
(
  typ_id number CONSTRAINT pk_fahrzeugtyp PRIMARY KEY,
  fahrzeugtyp varchar2(20)
);

CREATE TABLE fahrzeug_fahrzeugtyp
(
  typ_id number,
  kfz_kennzeichen varchar2(20),
  CONSTRAINT pk_fahrzeug_fahrzeugtyp PRIMARY KEY (typ_id, kfz_kennzeichen),
  CONSTRAINT fk_fahrzeugtyp FOREIGN KEY (typ_id) REFERENCES fahrzeugtyp(typ_id),
  CONSTRAINT fk_ff_fahrzeug FOREIGN KEY (kfz_kennzeichen) REFERENCES fahrzeug(kfz_kennzeichen)
);

INSERT INTO parkhaus (parkhaus_id) VALUES (1);

COMMIT;


prompt Die Tabellen wurden erfolgreich erstellt!
prompt

