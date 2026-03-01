# Book API - Backend Engineering Assignment

Simple Spring Boot REST API for managing books with full CRUD and advanced query support.

Postman Screenshots

POST:


<img width="449" height="602" alt="Screenshot 2026-02-28 at 9 48 27 pm" src="https://github.com/user-attachments/assets/93d36dc8-3377-4ac8-9fb2-548988803bdb" />



GET: Get All


<img width="442" height="662" alt="Screenshot 2026-02-28 at 9 53 14 pm" src="https://github.com/user-attachments/assets/9922be93-3a54-43d0-8a94-9562b2346af7" />



GET: Get ID


<img width="466" height="640" alt="Screenshot 2026-02-28 at 9 53 35 pm" src="https://github.com/user-attachments/assets/754b084d-766e-41e7-b35b-196c9a416105" />



PUT: 


<img width="449" height="609" alt="Screenshot 2026-02-28 at 9 54 12 pm" src="https://github.com/user-attachments/assets/c7f5ad51-c6f3-47ed-b9dc-924719b52862" />



PATCH:


<img width="447" height="617" alt="Screenshot 2026-02-28 at 9 54 28 pm" src="https://github.com/user-attachments/assets/8d4cc7cc-99c4-4d4e-982b-463509e3fd5b" />



GET: Pagination


<img width="449" height="692" alt="Screenshot 2026-02-28 at 9 54 50 pm" src="https://github.com/user-attachments/assets/9af35fad-a421-4a13-9097-e2e1d2ff3612" />



GET: Advanced Search


<img width="452" height="617" alt="Screenshot 2026-02-28 at 9 55 05 pm" src="https://github.com/user-attachments/assets/96b464b2-8700-438d-968f-6e08284b9947" />



DEL:


<img width="450" height="514" alt="Screenshot 2026-02-28 at 9 55 47 pm" src="https://github.com/user-attachments/assets/cf606b87-38ff-4938-8499-9d4b3e69efd8" />

## Tech Stack
- Java 17
- Spring Boot 3
- Maven

## How to Run
1. Open terminal in this project folder.
2. Run:
   - `mvn spring-boot:run`
3. Base URL:
   - `http://localhost:8080`

## API Endpoints

### 1) Get all books
- **Method:** `GET`
- **URL:** `/api/books`

### 2) Get book by ID
- **Method:** `GET`
- **URL:** `/api/books/{id}`

### 3) Create book
- **Method:** `POST`
- **URL:** `/api/books`
- **Body (JSON):**
```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "genre": "Software Engineering",
  "publishedYear": 2008
}
```

### 4) Update book (full update)
- **Method:** `PUT`
- **URL:** `/api/books/{id}`
- **Body (JSON):**
```json
{
  "title": "Refactoring",
  "author": "Martin Fowler",
  "genre": "Software Engineering",
  "publishedYear": 2018
}
```

### 5) Partial update book
- **Method:** `PATCH`
- **URL:** `/api/books/{id}`
- **Body (JSON example):**
```json
{
  "genre": "Computer Science",
  "publishedYear": 2009
}
```

### 6) Delete book
- **Method:** `DELETE`
- **URL:** `/api/books/{id}`

### 7) Get books with pagination
- **Method:** `GET`
- **URL:** `/api/books/page?page=0&size=5`

### 8) Advanced search (filter + sort + pagination)
- **Method:** `GET`
- **URL:** `/api/books/search`
- **Query Parameters (all optional except page/size defaults):**
  - `title` (contains, case-insensitive)
  - `author` (contains, case-insensitive)
  - `genre` (contains, case-insensitive)
  - `minYear` (integer)
  - `maxYear` (integer)
  - `sortBy` = `id | title | author | genre | publishedYear`
  - `sortDir` = `asc | desc`
  - `page` (default `0`)
  - `size` (default `10`)
- **Example:**
  - `/api/books/search?author=martin&minYear=2000&sortBy=title&sortDir=asc&page=0&size=5`

The endpoint processes data in this order:
1. Filter
2. Sort
3. Paginate

## Postman Screenshots (Required)
Add screenshots for each endpoint result in this section before submitting your repo URL:

1. GET all books  
2. GET book by ID  
3. POST create book  
4. PUT update book  
5. PATCH partial update  
6. DELETE book  
7. GET with pagination  
8. GET advanced filter/sort/pagination

## Notes
- Data is stored in-memory using a `ConcurrentHashMap` (no database required for this assignment).
- IDs are auto-generated.
