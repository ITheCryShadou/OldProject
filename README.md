# Exam Backend Template

Reusable Spring Boot REST API backend template for Java exams. The main entity is `Item`, so the project can become a music album review app, game review app, book library app, product catalog, restaurant review app, or another similar theme.

## Technologies

- Java 17+
- Spring Boot 3
- Maven
- Spring Web
- Spring Security
- JWT
- Spring Data JPA
- Bean Validation
- H2 database by default
- PostgreSQL driver included for switching database
- Lombok
- JUnit 5, Mockito, MockMvc

Lombok dependency is in `pom.xml`:

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

## Project Structure

```text
src/main/java/com/example/template/
  TemplateApplication.java
  config/
    DataInitializer.java
    SecurityConfig.java
  controller/
    AdminCategoryController.java
    AdminController.java
    AuthController.java
    CategoryController.java
    CommentController.java
    FavoriteController.java
    ItemController.java
    RatingController.java
  dto/
  entity/
  enums/
  exception/
  repository/
  security/
  service/
  specification/
```

## Database Structure

- `users`: registered users with `username`, `email`, `password`, `blocked`
- `roles`: `USER`, `ADMIN`
- `user_roles`: many-to-many users and roles
- `items`: main records created by users
- `categories`: item categories, genres, types, or brands
- `comments`: comments/reviews for items
- `ratings`: rating value from 1 to 5, unique per user and item
- `favorites`: favorite items, unique per user and item

Main relations:

- one user has many items
- one item belongs to one user
- one item belongs to one category
- one item has many comments
- one user has many comments
- one user can rate and favorite many items

## Environment Variables

JWT secret is not hardcoded. Set it before running:

```bash
export JWT_SECRET="change-this-to-at-least-32-characters"
export ADMIN_USERNAME="admin"
export ADMIN_EMAIL="admin@example.com"
export ADMIN_PASSWORD="admin123"
```

PowerShell:

```powershell
$env:JWT_SECRET="change-this-to-at-least-32-characters"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="admin123"
```

`ADMIN_*` variables are optional. If they are present, the app creates a demo admin user. The app always creates `USER` and `ADMIN` roles.

## How To Run

```bash
mvn spring-boot:run
```

H2 console:

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:exam_template
username: sa
password: empty
```

## PostgreSQL Example

In `application.yml`, replace the H2 datasource with:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/exam_template
    username: postgres
    password: your_password
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
```

## How To Test

```bash
mvn test
```

Included tests:

- `RatingServiceTest`: user cannot rate the same item twice
- `ItemServiceTest`: user cannot update another user's item
- `CategoryControllerTest`: public category endpoint returns data

## Endpoints

Auth:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`

Items:

- `GET /api/items`
- `GET /api/items/{id}`
- `POST /api/items`
- `PUT /api/items/{id}`
- `DELETE /api/items/{id}`
- `GET /api/items/my`

Filtering for `GET /api/items`:

- `page`
- `size`
- `sortBy`
- `sortDirection`
- `categoryId`
- `userId`
- `status`
- `keyword`
- `minRating`
- `createdAfter`
- `createdBefore`

Categories:

- `GET /api/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`

Comments:

- `POST /api/items/{itemId}/comments`
- `PUT /api/comments/{commentId}`
- `DELETE /api/comments/{commentId}`

Ratings:

- `POST /api/items/{itemId}/ratings`
- `PUT /api/items/{itemId}/ratings`
- `GET /api/items/{itemId}/ratings/average`

Favorites:

- `POST /api/items/{itemId}/favorites`
- `DELETE /api/items/{itemId}/favorites`
- `GET /api/favorites/my`

Admin:

- `GET /api/admin/users`
- `PUT /api/admin/users/{id}/block`
- `PUT /api/admin/users/{id}/activate`
- `DELETE /api/admin/items/{id}`
- `PUT /api/admin/items/{id}/status`
- `GET /api/admin/statistics`

## Business Logic

- Duplicate emails are not allowed.
- Passwords are hashed with BCrypt.
- New registered users receive `USER` role.
- Blocked users cannot create items, comments, ratings, or favorites.
- Users can update/archive only their own items.
- Admin can update status or delete any item.
- Users can edit/delete only their own comments.
- Admin can delete any comment.
- A user can rate the same item only once.
- Rating value must be 1 to 5.
- A user can favorite the same item only once.
- Category cannot be deleted if it has active items.

## How To Adapt To Another Theme

Read `EXAM_ADAPTATION_GUIDE.md`.

Short version:

- `Item` -> `Album`, `Game`, `Book`, `Movie`, `Product`
- `Category` -> `Genre`, `Type`, `Brand`
- `Comment` -> `Review` or keep `Comment`
- `Rating` usually stays `Rating`
- `Favorite` usually stays `Favorite`

## What To Memorize For The Exam

- Controller -> Service -> Repository architecture
- DTOs protect API from exposing JPA entities directly
- `@Valid` plus Bean Validation annotations
- `@ManyToOne`, `@ManyToMany`, and unique constraints
- JWT filter reads `Authorization: Bearer token`
- `SecurityConfig` decides which endpoints are public and which require roles
- Owner checks belong in service methods, not only in frontend
- Global exception handler returns clean JSON
- `JpaSpecificationExecutor` helps implement filtering

## What Can Be Copied Almost Without Changes

- Auth and JWT security
- User and role model
- Global exceptions
- Rating, favorite, comment logic
- Pagination and filtering pattern
- Test structure

## What Must Be Renamed Depending On The Theme

- `Item` class and related DTO/repository/service/controller
- `/api/items` endpoint
- item fields such as `title`, `description`, maybe add `author`, `artist`, `platform`, `brand`
- `Category` if the assignment calls it `Genre`, `Type`, or `Brand`

## If You Have Very Little Time

Implement the minimum useful version:

1. Auth with register/login/JWT
2. `Item` and `Category` entities
3. Item CRUD with owner check
4. Admin role with one admin endpoint
5. Rating with unique user + item rule
6. Global exception handler
7. README endpoint list
