-- MySQL dump 10.13  Distrib 8.0.38, for Win64 (x86_64)
--
-- Host: localhost    Database: db_rrhh
-- ------------------------------------------------------
-- Server version	8.0.37

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `acciones`
--

DROP TABLE IF EXISTS `acciones`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acciones` (
  `idAccion` int NOT NULL AUTO_INCREMENT,
  `idEmpleado` int NOT NULL,
  `tipoAccion` varchar(256) DEFAULT NULL,
  `detalleAccion` text,
  `fechaAccion` date DEFAULT NULL,
  PRIMARY KEY (`idAccion`),
  KEY `idEmpleado` (`idEmpleado`),
  CONSTRAINT `acciones_ibfk_1` FOREIGN KEY (`idEmpleado`) REFERENCES `empleado` (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acciones`
--

LOCK TABLES `acciones` WRITE;
/*!40000 ALTER TABLE `acciones` DISABLE KEYS */;
INSERT INTO `acciones` VALUES (1,1,'Actualización','Actualización de informacion para el empleado: Herlinda Emperatriz Barrios Hernandez','2024-11-06'),(2,2,'Nuevo usuario','Nuevas credenciales para el usuario: Nelson Alejandro Gomez Pérez','2024-11-08'),(3,4,'Nuevo usuario','Nuevas credenciales para el usuario: Abner Azael Gonzales Barrios','2024-11-08'),(4,2,'Nuevo contrato','Se creado un nuevo contrato de tipo Temporal con una duracion de 6 meses para el empleado Nelson Alejandro Gomez Pérez','2024-11-09');
/*!40000 ALTER TABLE `acciones` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ausencias`
--

DROP TABLE IF EXISTS `ausencias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ausencias` (
  `idAusencia` int NOT NULL AUTO_INCREMENT,
  `idEmpleado` int NOT NULL,
  `FechaIncio` date DEFAULT NULL,
  `FechaFinal` date DEFAULT NULL,
  `motivo` varchar(50) DEFAULT NULL,
  `estado` enum('En espera','Activa','Finalizada','Cancelada') DEFAULT NULL,
  `diasTomados` int DEFAULT NULL,
  `FechaAutorizacion` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`idAusencia`),
  KEY `idEmpleado` (`idEmpleado`),
  CONSTRAINT `ausencias_ibfk_1` FOREIGN KEY (`idEmpleado`) REFERENCES `empleado` (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ausencias`
--

LOCK TABLES `ausencias` WRITE;
/*!40000 ALTER TABLE `ausencias` DISABLE KEYS */;
INSERT INTO `ausencias` VALUES (1,4,'2024-10-05','2024-10-09','Vacaciones','Finalizada',3,'2024-11-04 16:58:19'),(2,4,'2024-10-10','2024-10-17','Enfermedad','Finalizada',5,'2024-11-04 16:58:19'),(3,3,'2024-11-04','2024-11-14','Suspensión médica','En espera',9,'2024-11-04 16:58:19');
/*!40000 ALTER TABLE `ausencias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contrato`
--

DROP TABLE IF EXISTS `contrato`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contrato` (
  `idContrato` int NOT NULL AUTO_INCREMENT,
  `idEmpleado` int DEFAULT NULL,
  `nombre` varchar(100) DEFAULT NULL,
  `fechaContrato` date DEFAULT NULL,
  `tipoContrato` varchar(50) DEFAULT NULL,
  `duracionContrato` enum('6 meses','1 año','18 meses','Indefinido') DEFAULT NULL,
  `salario` decimal(10,2) DEFAULT NULL,
  `fechaFinalContrato` date DEFAULT NULL,
  `estadoContrato` enum('En espera','Activo','Terminado','Cancelado') DEFAULT 'En espera',
  `terminado` enum('Si','No') DEFAULT 'No',
  PRIMARY KEY (`idContrato`),
  KEY `fk_empleado` (`idEmpleado`),
  CONSTRAINT `fk_empleado` FOREIGN KEY (`idEmpleado`) REFERENCES `empleado` (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contrato`
--

LOCK TABLES `contrato` WRITE;
/*!40000 ALTER TABLE `contrato` DISABLE KEYS */;
INSERT INTO `contrato` VALUES (1,1,'Herlinda Emperatriz Barrios Hernandez','2024-11-01','Temporal','18 meses',7500.00,'2026-05-01','Activo','No'),(2,3,'Marlon Yovany Zetino Barrios','2024-11-15','Indefinido','Indefinido',12000.00,NULL,'En espera','No'),(3,4,'Abner Azael Gonzales Barrios','2024-06-15','Temporal','6 meses',4300.00,'2024-11-01','Terminado','Si'),(4,2,'Nelson Alejandro Gomez Pérez','2024-11-16','Temporal','6 meses',4500.00,'2025-05-16','En espera','No');
/*!40000 ALTER TABLE `contrato` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `empleado`
--

DROP TABLE IF EXISTS `empleado`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `empleado` (
  `idEmpleado` int NOT NULL AUTO_INCREMENT,
  `DPI` varchar(13) NOT NULL,
  `nombres` varchar(100) NOT NULL,
  `apellidos` varchar(100) NOT NULL,
  `direccion` text NOT NULL,
  `telefono` varchar(15) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `IGSS` varchar(20) DEFAULT NULL,
  `NIT` varchar(13) DEFAULT NULL,
  `telEmergencia` varchar(15) DEFAULT NULL,
  `estadoCivil` enum('Soltero','Casado') NOT NULL,
  `fechaNacimiento` date DEFAULT NULL,
  `fechaContratacion` date DEFAULT NULL,
  `nivelAcademico` enum('Primario','Básico','Diversificado','Universitario','Magister','Doctorado') NOT NULL,
  `tituloObtenido` varchar(100) DEFAULT NULL,
  `departamentoAsignado` enum('Recursos Humanos','Contabilidad','Ventas','Producción') NOT NULL,
  `puestoAsignado` varchar(100) DEFAULT NULL,
  `salario` double DEFAULT NULL,
  `vacaciones` int DEFAULT NULL,
  `ultimaActualizacionVacaciones` date DEFAULT NULL,
  `estado` enum('Activo','Inactivo') DEFAULT 'Activo',
  PRIMARY KEY (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `empleado`
--

LOCK TABLES `empleado` WRITE;
/*!40000 ALTER TABLE `empleado` DISABLE KEYS */;
INSERT INTO `empleado` VALUES (1,'3432832552215','Herlinda Emperatriz','Barrios Hernandez','Villas del milagro, chinautla','56981018','hbarrios@gmail.com','3432832552215','94766452','37575625','Casado','1965-03-26','2024-07-17','Diversificado','Bachiller en ciencias y letras','Producción','Supervisora de Calidad',7500,0,'2024-10-17','Activo'),(2,'2525451020101','Nelson Alejandro','Gomez Pérez','Zona 12, Guatemala','41178398','ngomez@gmail.com','2525451020101','4578956P','24846510','Soltero','1997-04-19','2024-10-01','Diversificado','Administración de empresas','Ventas','Vendedor auxiliar',4500,0,'2024-10-01','Activo'),(3,'3432832552215','Marlon Yovany','Zetino Barrios','Villas del milagro','37575625','mzetino980@gmail.com','3432832552215','94766452','24849840','Soltero','1998-06-17','2024-09-15','Diversificado','Perito en electrónica','Contabilidad','Asistente de gerencia',12000,0,'2024-09-15','Activo'),(4,'3512874550101','Abner Azael','Gonzales Barrios','San miguel petapa','45651245','azael123@gmail.com','3512874550101','78450201','26564515','Casado','1980-11-01','2024-06-01','Básico','Tercero básico','Recursos Humanos','Asistente',4300,1,'2024-10-30','Activo');
/*!40000 ALTER TABLE `empleado` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimientopersonal`
--

DROP TABLE IF EXISTS `movimientopersonal`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimientopersonal` (
  `idMovimiento` int NOT NULL AUTO_INCREMENT,
  `idEmpleado` int NOT NULL,
  `departamentoAnterior` varchar(35) DEFAULT NULL,
  `puestoAnterior` varchar(50) DEFAULT NULL,
  `salarioAnterior` decimal(10,2) DEFAULT NULL,
  `motivo` varchar(35) NOT NULL,
  `fechaMovimiento` date NOT NULL,
  `nuevoDepartamento` varchar(35) DEFAULT NULL,
  `nuevoPuesto` varchar(50) DEFAULT NULL,
  `nuevoSalario` decimal(10,2) DEFAULT NULL,
  `estadoActual` enum('Activo','Eliminado') DEFAULT 'Activo',
  PRIMARY KEY (`idMovimiento`),
  KEY `idEmpleado` (`idEmpleado`),
  CONSTRAINT `movimientopersonal_ibfk_1` FOREIGN KEY (`idEmpleado`) REFERENCES `empleado` (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimientopersonal`
--

LOCK TABLES `movimientopersonal` WRITE;
/*!40000 ALTER TABLE `movimientopersonal` DISABLE KEYS */;
INSERT INTO `movimientopersonal` VALUES (1,1,'Producción','Supervisora de Calidad',7500.00,'Promoción','2024-10-30','Producción','Subgerente de Calidad',8500.00,'Activo'),(2,1,'Producción','Supervisora de Calidad',7500.00,'Ascenso','2024-10-05','Producción','Gerente de Calidad',10000.00,'Eliminado'),(3,2,'Ventas','Vendedor auxiliar',4500.00,'Cambio de puesto','2024-10-30','Ventas','Vendedor',5500.00,'Eliminado'),(4,3,'Producción','Técnico de matenimiento',6500.00,'Transferencia','2024-10-31','Contabilidad','Contador',7000.00,'Activo'),(5,3,'Contabilidad','Contador',7000.00,'Ascenso','2024-11-02','Contabilidad','Asistente de gerencia',12000.00,'Activo');
/*!40000 ALTER TABLE `movimientopersonal` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `idUsuario` int NOT NULL AUTO_INCREMENT,
  `idEmpleado` int NOT NULL,
  `usuario` varchar(128) DEFAULT NULL,
  `contraseña` varchar(128) DEFAULT NULL,
  `tipoUsuario` varchar(128) DEFAULT NULL,
  `estado` enum('Activo','Inactivo') DEFAULT NULL,
  PRIMARY KEY (`idUsuario`),
  KEY `idEmpleado` (`idEmpleado`),
  CONSTRAINT `usuarios_ibfk_1` FOREIGN KEY (`idEmpleado`) REFERENCES `empleado` (`idEmpleado`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,3,'mzetino','proyecto','Administrador','Activo'),(2,2,'pikachu','pika123','Reclutador','Activo'),(3,4,'abner','sistemas','Operador','Activo');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2024-11-09 14:46:00
