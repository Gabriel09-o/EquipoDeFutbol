CREATE DATABASE Futbol;
USE Futbol;

CREATE TABLE players (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL UNIQUE
);
 
CREATE TABLE training_sessions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  week_start_date DATE NOT NULL,
  session_number  TINYINT NOT NULL,
  training_date   DATE NOT NULL,
  UNIQUE (week_start_date, session_number)
);
 
CREATE TABLE training_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  training_session_id BIGINT NOT NULL,
  player_id BIGINT NOT NULL,
  shooting_power DECIMAL(6,2) NOT NULL,
  speed DECIMAL(6,2) NOT NULL,
  effective_passes SMALLINT NOT NULL,
  score DECIMAL(8,4) NOT NULL,
  FOREIGN KEY (training_session_id) REFERENCES training_sessions(id),
  FOREIGN KEY (player_id) REFERENCES players(id),
  UNIQUE (training_session_id, player_id)
);
 