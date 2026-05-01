# Compte Rendu – Mini Projet Java Avancé / Architectures Logicielles
**ISG Bizerte** | Wafa Neji Stancati & Hela Jabbar

---

## 1. Structure du projet

```
school-microservice/
├── pom.xml
└── src/main/
    ├── java/edu/isgb/school/
    │   ├── SchoolMicroserviceApplication.java
    │   ├── entities/
    │   │   ├── Adresse.java
    │   │   ├── School.java
    │   │   ├── Department.java
    │   │   ├── Student.java
    │   │   ├── Instructor.java
    │   │   └── Course.java
    │   ├── repositories/
    │   │   ├── SchoolRepository.java
    │   │   ├── StudentRepository.java
    │   │   ├── InstructorRepository.java
    │   │   └── CourseRepository.java
    │   ├── services/
    │   │   └── SchoolService.java
    │   └── test/
    │       └── TestSchoolController.java
    └── resources/
        └── application.properties
```

---

## 2. Mappings JPA – Justification des choix

### 2.1 School ↔ Department (Question 1 & 2)

**Relation : OneToMany / ManyToOne**

| Cas | Schéma | Bidirectionnel? | Retenu? |
|-----|--------|-----------------|---------|
| Cas 1 | Table unique avec DTYPE | Non | ❌ Mauvaise normalisation |
| **Cas 2** | **FK school_id dans department** | **Oui** | **✅ Retenu** |
| Cas 3 | Table de jointure | Non | ❌ Overhead inutile pour 1-N |

**Justification :** Le Cas 2 bidirectionnel est le plus adapté. Une FK dans la table `department` est simple, efficace et évite les jointures inutiles. La bidirectionnalité permet de naviguer dans les deux sens (school.getDepartments() et dept.getSchool()).

```java
// School (côté inverse)
@OneToMany(mappedBy = "school", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Department> departments;

// Department (côté propriétaire – porte la FK)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "school_id")
private School school;
```

---

### 2.2 Student ↔ Adresse (Question 3 & 4)

**Relation : @Embedded (valeur intégrée)**

| Cas | Schéma | Bidirectionnel? | Retenu? |
|-----|--------|-----------------|---------|
| **Cas 1** | **Colonnes d'Adresse dans la table Student** | **Unidirectionnel** | **✅ Retenu** |
| Cas 2 | Table séparée adresse avec FK | Non | ❌ Surcoût pour une valeur simple |
| Cas 3 | Table de jointure | Non | ❌ Inutile pour une valeur scalaire |

**Justification :** Adresse est une **valeur** (pas une entité indépendante). Elle n'a pas d'identité propre et vit uniquement dans le contexte d'un Student. `@Embeddable / @Embedded` évite une table et une jointure inutiles. La navigabilité est **unidirectionnelle** (Student → Adresse) comme demandé.

```java
// Adresse.java
@Embeddable
public class Adresse { ... }

// Student.java
@Embedded
private Adresse adresse;
```

---

### 2.3 Instructor ↔ Course (Question 5 & 6)

**Relation : OneToMany / ManyToOne bidirectionnelle**

| Cas | Schéma | Bidirectionnel? | Retenu? |
|-----|--------|-----------------|---------|
| Cas 1 | Table de jointure | Non | ❌ Overhead inutile pour 1-N |
| **Cas 2** | **FK instructor_id dans course** | **Oui** | **✅ Retenu** |

**Justification :** Même raisonnement que School/Department. FK dans `course` est la solution standard pour une relation 1-N. La bidirectionnalité permet `instructor.getCourses()` et `course.getInstructor()`.

```java
// Instructor (côté inverse)
@OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Course> courses;

// Course (côté propriétaire – porte la FK)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "instructor_id")
private Instructor instructor;
```

---

### 2.4 Instructor ↔ School (ManyToMany)

**Relation : ManyToMany bidirectionnelle**

Un instructeur peut enseigner dans plusieurs écoles ; une école peut avoir plusieurs instructeurs → table de jointure obligatoire.

```java
// Instructor (côté propriétaire)
@ManyToMany
@JoinTable(name = "instructor_school",
    joinColumns = @JoinColumn(name = "instructor_id"),
    inverseJoinColumns = @JoinColumn(name = "school_id"))
private List<School> schools;

// School (côté inverse)
@ManyToMany(mappedBy = "schools")
private List<Instructor> instructors;
```

---

## 3. Schéma final de la base de données (schooldb)

```
TABLE school          : id, name, address
TABLE department      : id, name, description, school_id (FK → school.id)
TABLE student         : id, first_name, last_name, email,
                        rue, ville, code_postal, pays,
                        school_id (FK → school.id)
TABLE instructor      : id, first_name, last_name, email, specialty
TABLE course          : id, title, description, credits,
                        instructor_id (FK → instructor.id)
TABLE instructor_school: instructor_id (FK), school_id (FK)
```

---

## 4. Architecture en couches

```
HTTP Request
     │
     ▼
┌─────────────────────────────┐
│   TestSchoolController       │  ← Couche Présentation (REST)
│   (package test)             │     Reçoit les requêtes HTTP
└────────────┬────────────────┘
             │ appelle
             ▼
┌─────────────────────────────┐
│   SchoolService              │  ← Couche Service (Métier)
│   (package services)         │     Contient UNIQUEMENT la logique métier
└────────────┬────────────────┘
             │ appelle
             ▼
┌─────────────────────────────┐
│   *Repository interfaces     │  ← Couche Repository (Données)
│   (package repositories)     │     Spring Data JPA
└────────────┬────────────────┘
             │
             ▼
┌─────────────────────────────┐
│   Base de données H2/MySQL   │  ← Couche Persistance
└─────────────────────────────┘
```

---

## 5. Endpoints REST – Guide Postman

### Base URL : `http://localhost:8080/api`

#### SCHOOL
| Méthode | URL | Description |
|---------|-----|-------------|
| POST | `/schools` | (a) Créer une school |
| GET | `/schools/{id}` | (b) Récupérer une school |
| GET | `/schools` | Lister toutes les schools |

#### STUDENT
| Méthode | URL | Description |
|---------|-----|-------------|
| POST | `/schools/{schoolId}/students` | (c) Créer un student |
| GET | `/students` | (d) Lister tous les students |

#### INSTRUCTOR
| Méthode | URL | Description |
|---------|-----|-------------|
| POST | `/instructors` | (e) Créer un instructor |
| GET | `/instructors?lastName=Neji` | (f) Lister par nom |
| GET | `/instructors/{id}` | (g) Récupérer par id |

#### COURSE
| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/courses/{id}` | (h) Récupérer un course |
| GET | `/instructors/{id}/courses` | (i) Courses d'un instructor |
| POST | `/instructors/{id}/courses` | (j) Ajouter un course |

---

## 6. Exemples de body JSON pour Postman

### Créer une School
```json
POST /api/schools
{
  "name": "ISG Bizerte",
  "address": "Bizerte, Tunisie",
  "departments": [
    { "name": "Informatique", "description": "Dept. Info" },
    { "name": "Gestion", "description": "Dept. Gestion" }
  ]
}
```

### Créer un Student
```json
POST /api/schools/1/students
{
  "firstName": "Ali",
  "lastName": "Ben Salah",
  "email": "ali@isgb.tn",
  "adresse": {
    "rue": "5 Rue de la République",
    "ville": "Bizerte",
    "codePostal": "7000",
    "pays": "Tunisie"
  }
}
```

### Créer un Instructor avec des cours
```json
POST /api/instructors
{
  "firstName": "Wafa",
  "lastName": "Neji",
  "email": "wafa@isgb.tn",
  "specialty": "Java & Architecture",
  "courses": [
    { "title": "Java Avancé", "description": "Spring Boot", "credits": 3 },
    { "title": "Architecture Logicielle", "description": "Microservices", "credits": 4 }
  ]
}
```

### Ajouter un cours à un instructor existant
```json
POST /api/instructors/1/courses
{
  "title": "Design Patterns",
  "description": "GoF patterns en Java",
  "credits": 2
}
```

---

## 7. Lancer l'application

```bash
cd school-microservice
mvn spring-boot:run
```

- **API REST** : http://localhost:8080/api
- **Console H2** : http://localhost:8080/h2-console
  - JDBC URL : `jdbc:h2:mem:schooldb`
  - User : `sa` | Password : *(vide)*
