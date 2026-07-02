CREATE DATABASE IF NOT EXISTS ms_scrap_diputados;
CREATE DATABASE IF NOT EXISTS ms_scrap_locations;
CREATE DATABASE IF NOT EXISTS ms_profile;
CREATE DATABASE IF NOT EXISTS ms_notifications;
CREATE DATABASE IF NOT EXISTS ms_scrap_voting;
CREATE DATABASE IF NOT EXISTS ms_scrap_attendance;

--  Exequiel
CREATE USER 'user_scrap_diputados'@'%' IDENTIFIED BY 'ms.SDiputados.1';
GRANT ALL PRIVILEGES ON ms_scrap_diputados.* TO 'user_scrap_diputados'@'%';


CREATE USER 'user_scrap_locations'@'%' IDENTIFIED BY 'ms.SLocations.1';
GRANT ALL PRIVILEGES ON ms_scrap_locations.* TO 'user_scrap_locations'@'%';


CREATE USER 'user_profiles'@'%' IDENTIFIED BY 'ms.Profiles.1';
GRANT ALL PRIVILEGES ON ms_profile.* TO 'user_profiles'@'%';


--  Fabián
CREATE USER 'user_notifications'@'%' IDENTIFIED BY 'ms.Notifications.1';
GRANT ALL PRIVILEGES ON ms_notifications.* TO 'user_notifications'@'%';


CREATE USER 'user_voting'@'%' IDENTIFIED BY 'ms.Voting.1';
GRANT ALL PRIVILEGES ON ms_scrap_voting.* TO 'user_voting'@'%';


CREATE USER 'user_attendance'@'%' IDENTIFIED BY 'ms.Attendance.1';
GRANT ALL PRIVILEGES ON ms_scrap_attendance.* TO 'user_attendance'@'%';

-- FLUSH PRIVILEGES