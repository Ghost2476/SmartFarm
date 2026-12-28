DROP DATABASE IF EXISTS smartfarm;
CREATE DATABASE smartfarm CHARACTER SET utf8mb4;
USE smartfarm;

CREATE TABLE crop (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL UNIQUE,
  daily_need_l INT NOT NULL CHECK (daily_need_l > 0)
);

CREATE TABLE water_tank (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL UNIQUE,
  capacity_l INT NOT NULL CHECK (capacity_l > 0),
  level_l INT NOT NULL CHECK (level_l >= 0),
  CHECK (level_l <= capacity_l)
);

CREATE TABLE valve (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL UNIQUE,
  tank_id INT NOT NULL,
  FOREIGN KEY (tank_id) REFERENCES water_tank(id)
);

CREATE TABLE parcel (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL,
  area_m2 DECIMAL(10,2) NOT NULL CHECK (area_m2 > 0),
  crop_id INT NOT NULL,
  valve_id INT NOT NULL,
  moisture INT NOT NULL CHECK (moisture BETWEEN 0 AND 100),
  min_moisture INT NOT NULL CHECK (min_moisture BETWEEN 0 AND 100),
  FOREIGN KEY (crop_id) REFERENCES crop(id),
  FOREIGN KEY (valve_id) REFERENCES valve(id)
);

CREATE TABLE irrigation_event (
  id INT AUTO_INCREMENT PRIMARY KEY,
  parcel_id INT NOT NULL,
  valve_id INT NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  water_used_l INT NOT NULL CHECK (water_used_l > 0),
  CHECK (end_time > start_time),
  FOREIGN KEY (parcel_id) REFERENCES parcel(id),
  FOREIGN KEY (valve_id) REFERENCES valve(id)
);

INSERT INTO crop(name, daily_need_l) VALUES ('Tomato',40),('Olive',25),('Wheat',15),('Pepper',35);
INSERT INTO water_tank(code, capacity_l, level_l) VALUES ('TANK-A',5000,3200),('TANK-B',3000,400);
INSERT INTO valve(code, tank_id) VALUES ('V-01',1),('V-02',1),('V-03',2);
INSERT INTO parcel(code,name,area_m2,crop_id,valve_id,moisture,min_moisture) VALUES
 ('P-001','North field',500,1,1,28,35),
 ('P-002','Olive grove',1200,2,2,52,30),
 ('P-003','East wheat',2000,3,2,41,25),
 ('P-004','Pepper rows',350,4,3,22,35);
INSERT INTO irrigation_event(parcel_id,valve_id,start_time,end_time,water_used_l) VALUES
 (1,1,'2026-12-27 06:00:00','2026-12-27 06:30:00',200),
 (2,2,'2026-12-27 07:00:00','2026-12-27 07:45:00',300),
 (4,3,'2026-12-28 06:00:00','2026-12-28 06:20:00',150);