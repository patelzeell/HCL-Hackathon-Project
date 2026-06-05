# HCL-Hackathon-Project
HCL Hackathon project – Microservices-based Credit Card Management System using Java, Spring Boot, Kafka, Docker, and MySQL for automated credit scoring, card approval, and customer onboarding.

## Hackathon Recognition

This project was developed as part of the HCL Hackathon.

🏆 Participated in the HCL Hackathon and developed a Credit Card Management System using a microservices architecture.

Certificate: [View Certificate](assets/Zeel%20Patel_HCLTech-Certificate.pdf)

# Z Bank Credit Card Management System

A microservices-based Credit Card Management System developed during the HCL Hackathon to automate the end-to-end credit card onboarding process for Z Bank.

## Overview

This solution enables customers to apply for new credit cards, evaluates their creditworthiness, automates card approval decisions, generates card credentials, and supports first-time customer login with secure PIN management.

The application follows a scalable microservices architecture using Spring Boot, Apache Kafka, Docker, and MySQL while leveraging Java 8+ functional programming features.

## Key Features

### 1. New Credit Card Application

* Customer onboarding with minimal input fields
* Basic personal and employment information capture
* Identity document validation
* Input format and mandatory field validations

### 2. Customer Credit Rating Engine

* Retrieves existing credit scores when available
* Calculates credit scores based on:

  * Annual salary
  * Number of existing credit cards
* Automated credit assessment and score assignment

### 3. Credit Card Approval & Activation

* Automated card approval/rejection workflow
* Dynamic card allocation based on credit score:

  * Platinum Card – $40,000 Limit
  * Gold Card – $20,000 Limit
  * Visa Card – $10,000 Limit
* Additional document request workflow for low-credit customers
* Automatic generation of card number and first-time PIN

### 4. First-Time Login & PIN Setup

* Secure first-time authentication
* Default PIN verification
* PIN reset and activation process
* Customer audit trail generation

## Technical Highlights

* Microservices Architecture
* RESTful APIs
* Event-Driven Communication using Apache Kafka
* Spring Boot Framework
* MySQL Database
* Docker Containerization
* Functional Programming with Java 8+
* Global Exception Handling
* Business Rule Validation
* Unit Testing
* Secure PIN Management

## Tech Stack

* Java 8+
* Spring Boot
* Apache Kafka
* MySQL
* Docker
* Maven
* JUnit

## Business Value

The system streamlines the credit card issuance process by automating customer onboarding, credit evaluation, card approval decisions, and account activation while ensuring scalability, maintainability, and reliability through modern microservice architecture.
