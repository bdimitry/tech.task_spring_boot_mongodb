# Library N+1 Fix

## What was wrong

The relational module started with a classic Hibernate N+1 pattern:

1. Load all `Author` rows.
2. Access `author.getBooks()` for each author.
3. Hibernate issues one extra query per author because `books` is `LAZY`.

That produces:

```text
1 query for authors + N queries for books
```

## What was changed

The module now follows the same service pattern as the main notes module:

- `LibraryController` depends on `LibraryService`
- `LibraryServiceImpl` contains the implementation
- `AuthorRepository` exposes an optimized query for the fixed path
- `LibraryRestExceptionHandler` keeps HTTP concerns out of the service layer

## How the fix works

The fixed endpoint uses:

```java
@Query("select distinct a from Author a left join fetch a.books order by a.id")
List<Author> findAllWithBooks();
```

This query loads authors and books in one round-trip through `JOIN FETCH`.

Result:

```text
1 query for authors and books together
```

## Why there are still two endpoints

- `GET /v1/library/authors/naive` keeps the broken version for learning
- `GET /v1/library/authors` uses the fixed query path

That makes it easy to compare behavior and query counts side by side.

## Current structure

```text
controller
  LibraryController

service
  LibraryService
  LibraryServiceImpl
  LibrarySeedData

repository
  AuthorRepository

exception
  LibraryNotFoundException
  LibraryRestExceptionHandler
```

## Files to inspect

- `src/main/java/com/example/task/library/controller/LibraryController.java`
- `src/main/java/com/example/task/library/service/LibraryService.java`
- `src/main/java/com/example/task/library/service/LibraryServiceImpl.java`
- `src/main/java/com/example/task/library/repository/AuthorRepository.java`
- `src/test/java/com/example/test/service/LibraryControllerIT.java`
