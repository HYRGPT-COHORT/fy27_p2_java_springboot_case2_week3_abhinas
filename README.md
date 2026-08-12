\# Issue Tracking System (ITS) — Microservices



Spring Boot microservices: Eureka Server, API Gateway, User, Project, Issue.



\## Ports

| Service         | Port |

|-----------------|------|

| Eureka Server   | 8761 |

| API Gateway     | 8080 |

| User Service    | 8081 |

| Project Service | 8082 |

| Issue Service   | 8083 |



\## Databases (MySQL, port 3306)

\- user\_db  -> User Service

\- project\_db -> Project Service

\- issue\_db -> Issue Service



\## Startup order

Eureka Server -> User/Project/Issue services -> API Gateway



\## Stack

Java 17, Spring Boot 3.2.x, Spring Cloud 2023.0.x



