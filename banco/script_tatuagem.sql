-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema Tatuagem
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema Tatuagem
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `Tatuagem` DEFAULT CHARACTER SET utf8 ;
USE `Tatuagem` ;

-- -----------------------------------------------------
-- Table `Tatuagem`.`clientes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `Tatuagem`.`clientes` (
  `id_cliente` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(45) NOT NULL,
  `telefone` VARCHAR(45) NULL,
  `email` VARCHAR(45) NULL,
  PRIMARY KEY (`id_cliente`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `Tatuagem`.`tatuadores`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `Tatuagem`.`tatuadores` (
  `id_tatuador` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(45) NOT NULL,
  `especialidade` VARCHAR(45) NULL,
  `comissao` DECIMAL(5,2) NULL,
  PRIMARY KEY (`id_tatuador`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `Tatuagem`.`estilos_arte`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `Tatuagem`.`estilos_arte` (
  `id_estilo` INT NOT NULL AUTO_INCREMENT,
  `nome_estilo` VARCHAR(45) NULL,
  PRIMARY KEY (`id_estilo`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `Tatuagem`.`agendamentos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `Tatuagem`.`agendamentos` (
  `id_agendamento` INT NOT NULL AUTO_INCREMENT,
  `data_hora` DATETIME NOT NULL,
  `status` VARCHAR(45) NULL,
  `tatuadores_id_tatuador` INT NOT NULL,
  `clientes_id_cliente` INT NOT NULL,
  PRIMARY KEY (`id_agendamento`),
  INDEX `fk_agendamentos_tatuadores_idx` (`tatuadores_id_tatuador` ASC) VISIBLE,
  INDEX `fk_agendamentos_clientes1_idx` (`clientes_id_cliente` ASC) VISIBLE,
  CONSTRAINT `fk_agendamentos_tatuadores`
    FOREIGN KEY (`tatuadores_id_tatuador`)
    REFERENCES `Tatuagem`.`tatuadores` (`id_tatuador`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_agendamentos_clientes1`
    FOREIGN KEY (`clientes_id_cliente`)
    REFERENCES `Tatuagem`.`clientes` (`id_cliente`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `Tatuagem`.`agendamentos_has_estilos_arte`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `Tatuagem`.`agendamentos_has_estilos_arte` (
  `agendamentos_id_agendamento` INT NOT NULL,
  `estilos_arte_id_estilo` INT NOT NULL,
  PRIMARY KEY (`agendamentos_id_agendamento`, `estilos_arte_id_estilo`),
  INDEX `fk_agendamentos_has_estilos_arte_estilos_arte1_idx` (`estilos_arte_id_estilo` ASC) VISIBLE,
  INDEX `fk_agendamentos_has_estilos_arte_agendamentos1_idx` (`agendamentos_id_agendamento` ASC) VISIBLE,
  CONSTRAINT `fk_agendamentos_has_estilos_arte_agendamentos1`
    FOREIGN KEY (`agendamentos_id_agendamento`)
    REFERENCES `Tatuagem`.`agendamentos` (`id_agendamento`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_agendamentos_has_estilos_arte_estilos_arte1`
    FOREIGN KEY (`estilos_arte_id_estilo`)
    REFERENCES `Tatuagem`.`estilos_arte` (`id_estilo`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
