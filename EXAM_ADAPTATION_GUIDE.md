# Exam Adaptation Guide

This project is intentionally generic. The main entity is `Item`, so you can rename it to the theme required by the exam.

## A. Music Album Review App

- `Item` -> `Album`
- `Category` -> `Genre`
- `title` -> `albumTitle` or keep `title`
- `description` -> `description`
- Add `artist` to `Album` if the task asks for it.
- Endpoint `/api/items` -> `/api/albums`

## B. Game Review App

- `Item` -> `Game`
- `Category` -> `Genre`
- `title` -> `gameTitle` or keep `title`
- Add `platform` or `developer` only if required.
- Endpoint `/api/items` -> `/api/games`

## C. Book Library App

- `Item` -> `Book`
- `Category` -> `Genre`
- `title` -> `bookTitle` or keep `title`
- Add `author` and maybe `isbn` if required.
- Endpoint `/api/items` -> `/api/books`

## D. Files Usually Renamed

- `Item.java`
- `ItemRepository.java`
- `ItemService.java`
- `ItemController.java`
- `ItemCreateRequest.java`
- `ItemUpdateRequest.java`
- `ItemResponse.java`
- `ItemFilterRequest.java`
- `ItemSpecification.java`
- endpoint path `/api/items`

Use IDE rename refactor if allowed. If doing it manually, rename class names first, then package imports, then endpoint paths.

## E. Files Usually Not Changed Much

- Auth classes and DTOs
- JWT security classes
- `AppUser`
- `Role`
- Exceptions
- `Rating`
- `Favorite`
- `Comment`
- `Category`, unless the theme calls it `Genre`, `Type`, or `Brand`

## Quick Rename Examples

| Generic | Music | Game | Book | Product |
| --- | --- | --- | --- | --- |
| Item | Album | Game | Book | Product |
| Category | Genre | Genre | Genre | Brand |
| Comment | Review | Review | Comment | Review |
| Rating | Rating | Rating | Rating | Rating |
| Favorite | Favorite | Favorite | Favorite | Favorite |

## Minimum Exam Version

If time is short, implement this order:

1. `AppUser`, `Role`, `Item`, `Category`
2. Auth with JWT
3. Item CRUD with owner check
4. Category list and admin category create
5. One extra business rule: unique rating per user and item
6. Global exception handler
7. README with endpoints and how to run

This minimum version already proves authentication, roles, relations, DTOs, validation, business logic, and layered architecture.
