CREATE DATABASE IF NOT EXISTS insurenext360_auth;
CREATE DATABASE IF NOT EXISTS insurenext360_customer;
CREATE DATABASE IF NOT EXISTS insurenext360_policy;
CREATE DATABASE IF NOT EXISTS insurenext360_claims;
CREATE DATABASE IF NOT EXISTS insurenext360_payment;
CREATE DATABASE IF NOT EXISTS insurenext360_notification;
CREATE DATABASE IF NOT EXISTS insurenext360_compliance;
CREATE DATABASE IF NOT EXISTS insurenext360_analytics;

GRANT ALL PRIVILEGES ON insurenext360_auth.*         TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_customer.*     TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_policy.*       TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_claims.*       TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_payment.*      TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_notification.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_compliance.*   TO 'root'@'%';
GRANT ALL PRIVILEGES ON insurenext360_analytics.*    TO 'root'@'%';
FLUSH PRIVILEGES;
