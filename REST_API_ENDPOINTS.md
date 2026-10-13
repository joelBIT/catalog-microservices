# Catalog Microservices REST API

This document describes the REST endpoints currently exposed by the Spring `@RestController` classes in the repository. The structure is intentionally OpenAPI-like, with examples based on the DTO records used by each service.

## Service overview

- Auth service: `/api/v1/auth`
- Game service: `/api/v1/games`, `/api/v1/developers`, `/api/v1/categories`, `/api/v1/publishers`, `/api/v1/favourites`
- Review service: `/api/v1/reviews`
- User service: `/api/v1/users`, `/api/v1/profiles`, `/api/v1/addresses`

Note: The examples below are illustrative payloads derived from the DTOs in the codebase. They reflect the request/response shapes that the controllers are designed to accept and return.

---

## 1) Auth Service

Base path: `/api/v1/auth`

### `POST /api/v1/auth/signup`

Register a new user.

Request body:

```json
{
  "email": "alice@example.com",
  "password": "StrongPassword123!"
}
```

Response:

- Status: `201 Created`
- Body: none (`void` in controller)

Example: the controller currently returns no payload; TODOs mention validation, password hashing, event publication, and cookie/JWT handling.

### `POST /api/v1/auth/signin`

Sign in an existing user.

Request body:

```json
{
  "email": "alice@example.com",
  "password": "StrongPassword123!"
}
```

Response:

- Status: `200 OK`
- Body: none in the controller; the service returns a `UserDTO` internally but is not exposed directly in the current method signature

### `PUT /api/v1/auth/password`

Change password for the authenticated user.

Request body:

```json
"newPassword123!"
```

Response:

- Status: `200 OK`
- Body: none (`void`)

### `PUT /api/v1/auth/email`

Change email for the authenticated user.

Request body:

```json
"new.email@example.com"
```

Response:

- Status: `200 OK`
- Body: none (`void`)

---

## 2) Game Service

### 2.1 Games

Base path: `/api/v1/games`

#### `GET /api/v1/games`

List games with pagination.

Query parameters:

- `pageNumber` (integer, optional, default `0`)
- `pageSize` (integer, optional, default `15`)

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "games": [
    {
      "id": 1,
      "title": "Cyberpunk 2077",
      "players": 1,
      "publisher": "CD Projekt Red",
      "developer": "CD Projekt Red",
      "cover": "https://example.com/covers/cyberpunk.jpg",
      "description": "A dystopian RPG adventure.",
      "rom": false,
      "category": "RPG",
      "releaseDate": "2020-12-10"
    }
  ]
}
```

#### `POST /api/v1/games`

Create a new game.

Request body:

```json
{
  "title": "Hades",
  "players": 1,
  "publisher": "Supergiant Games",
  "developer": "Supergiant Games",
  "cover": "https://example.com/covers/hades.jpg",
  "description": "A roguelike dungeon crawler.",
  "rom": false,
  "category": "ACTION",
  "releaseDate": "2020-09-17"
}
```

Response example:

```json
{
  "id": 12,
  "title": "Hades",
  "players": 1,
  "publisher": "Supergiant Games",
  "developer": "Supergiant Games",
  "cover": "https://example.com/covers/hades.jpg",
  "description": "A roguelike dungeon crawler.",
  "rom": false,
  "category": "ACTION",
  "releaseDate": "2020-09-17"
}
```

#### `PUT /api/v1/games`

Update an existing game.

Request body:

```json
{
  "id": 12,
  "title": "Hades",
  "players": 1,
  "publisher": "Supergiant Games",
  "developer": "Supergiant Games",
  "cover": "https://example.com/covers/hades.jpg",
  "description": "Updated description.",
  "rom": false,
  "category": "ACTION",
  "releaseDate": "2020-09-17"
}
```

Response example:

```json
{
  "id": 12,
  "title": "Hades",
  "players": 1,
  "publisher": "Supergiant Games",
  "developer": "Supergiant Games",
  "cover": "https://example.com/covers/hades.jpg",
  "description": "Updated description.",
  "rom": false,
  "category": "ACTION",
  "releaseDate": "2020-09-17"
}
```

#### `GET /api/v1/games/{game_id}`

Fetch a single game by ID.

Path parameter:

- `game_id` (long)

Response example:

```json
{
  "id": 12,
  "title": "Hades",
  "players": 1,
  "publisher": "Supergiant Games",
  "developer": "Supergiant Games",
  "cover": "https://example.com/covers/hades.jpg",
  "description": "A roguelike dungeon crawler.",
  "rom": false,
  "category": "ACTION",
  "releaseDate": "2020-09-17"
}
```

### 2.2 Developers

Base path: `/api/v1/developers`

#### `GET /api/v1/developers`

List all developer names.

Response example:

```json
[
  "CD Projekt Red",
  "Supergiant Games",
  "Nintendo"
]
```

#### `GET /api/v1/developers/{developer_name}/games`

List games by developer.

Response example:

```json
[
  {
    "id": 1,
    "title": "Cyberpunk 2077",
    "players": 1,
    "publisher": "CD Projekt Red",
    "developer": "CD Projekt Red",
    "cover": "https://example.com/covers/cyberpunk.jpg",
    "description": "A dystopian RPG adventure.",
    "rom": false,
    "category": "RPG",
    "releaseDate": "2020-12-10"
  }
]
```

### 2.3 Categories

Base path: `/api/v1/categories`

#### `GET /api/v1/categories`

List all category names.

Response example:

```json
[
  "RPG",
  "ACTION",
  "SIMULATION"
]
```

#### `GET /api/v1/categories/{category}/games`

List games by category.

Response example:

```json
[
  {
    "id": 1,
    "title": "Cyberpunk 2077",
    "players": 1,
    "publisher": "CD Projekt Red",
    "developer": "CD Projekt Red",
    "cover": "https://example.com/covers/cyberpunk.jpg",
    "description": "A dystopian RPG adventure.",
    "rom": false,
    "category": "RPG",
    "releaseDate": "2020-12-10"
  }
]
```

### 2.4 Publishers

Base path: `/api/v1/publishers`

#### `GET /api/v1/publishers`

List all publisher names.

Response example:

```json
[
  "CD Projekt Red",
  "Nintendo",
  "Valve"
]
```

#### `GET /api/v1/publishers/{publisher_name}/games`

List games by publisher.

Response example:

```json
[
  {
    "id": 2,
    "title": "Portal 2",
    "players": 2,
    "publisher": "Valve",
    "developer": "Valve",
    "cover": "https://example.com/covers/portal2.jpg",
    "description": "A critically acclaimed puzzle-platformer.",
    "rom": false,
    "category": "PUZZLE",
    "releaseDate": "2011-04-18"
  }
]
```

### 2.5 Favourites

Base path: `/api/v1/favourites`

#### `GET /api/v1/favourites/{favourite_id}`

Fetch a favourite entry by ID.

Response example:

```json
{
  "id": 7,
  "userId": 3,
  "game": {
    "id": 12,
    "title": "Hades",
    "players": 1,
    "publisher": "Supergiant Games",
    "developer": "Supergiant Games",
    "cover": "https://example.com/covers/hades.jpg",
    "description": "A roguelike dungeon crawler.",
    "rom": false,
    "category": "ACTION",
    "releaseDate": "2020-09-17"
  }
}
```

#### `GET /api/v1/favourites/user/{user_id}`

List favourites for a user.

Response example:

```json
[
  {
    "id": 7,
    "userId": 3,
    "game": {
      "id": 12,
      "title": "Hades",
      "players": 1,
      "publisher": "Supergiant Games",
      "developer": "Supergiant Games",
      "cover": "https://example.com/covers/hades.jpg",
      "description": "A roguelike dungeon crawler.",
      "rom": false,
      "category": "ACTION",
      "releaseDate": "2020-09-17"
    }
  }
]
```

#### `POST /api/v1/favourites`

Add a game to a user's favourites.

Request body:

```json
{
  "userId": 3,
  "gameId": 12
}
```

Response example:

```json
{
  "id": 7,
  "userId": 3,
  "game": {
    "id": 12,
    "title": "Hades",
    "players": 1,
    "publisher": "Supergiant Games",
    "developer": "Supergiant Games",
    "cover": "https://example.com/covers/hades.jpg",
    "description": "A roguelike dungeon crawler.",
    "rom": false,
    "category": "ACTION",
    "releaseDate": "2020-09-17"
  }
}
```

#### `DELETE /api/v1/favourites/{favourite_id}`

Delete a favourite item.

Response:

- Status: `200 OK`
- Body: none (`void`)

---

## 3) Review Service

Base path: `/api/v1/reviews`

### `GET /api/v1/reviews/{review_id}`

Fetch a single review by ID.

Response example:

```json
{
  "id": 99,
  "review": "Excellent story and soundtrack.",
  "heading": "Loved it",
  "gameId": 12,
  "reviewerId": 3,
  "reviewerName": "alice",
  "rating": 5,
  "date": "2026-10-13"
}
```

### `GET /api/v1/reviews`

List reviews with pagination.

Query parameters:

- `pageNumber` (integer, optional, default `0`)
- `pageSize` (integer, optional, default `15`)

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "reviews": [
    {
      "id": 99,
      "review": "Excellent story and soundtrack.",
      "heading": "Loved it",
      "gameId": 12,
      "reviewerId": 3,
      "reviewerName": "alice",
      "rating": 5,
      "date": "2026-10-13"
    }
  ]
}
```

### `GET /api/v1/reviews/user/{user_id}`

List reviews written by a specific user.

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "reviews": [
    {
      "id": 99,
      "review": "Excellent story and soundtrack.",
      "heading": "Loved it",
      "gameId": 12,
      "reviewerId": 3,
      "reviewerName": "alice",
      "rating": 5,
      "date": "2026-10-13"
    }
  ]
}
```

### `GET /api/v1/reviews/game/{game_id}`

List reviews for a specific game.

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "reviews": [
    {
      "id": 99,
      "review": "Excellent story and soundtrack.",
      "heading": "Loved it",
      "gameId": 12,
      "reviewerId": 3,
      "reviewerName": "alice",
      "rating": 5,
      "date": "2026-10-13"
    }
  ]
}
```

### `POST /api/v1/reviews`

Create a review.

Request body:

```json
{
  "review": "Excellent story and soundtrack.",
  "heading": "Loved it",
  "gameId": 12,
  "reviewerId": 3,
  "reviewerName": "alice",
  "rating": 5,
  "date": "2026-10-13"
}
```

Response example:

```json
{
  "id": 99,
  "review": "Excellent story and soundtrack.",
  "heading": "Loved it",
  "gameId": 12,
  "reviewerId": 3,
  "reviewerName": "alice",
  "rating": 5,
  "date": "2026-10-13"
}
```

### `PUT /api/v1/reviews`

Update an existing review.

Request body:

```json
{
  "id": 99,
  "review": "Actually, it was even better than expected.",
  "heading": "Still loved it",
  "gameId": 12,
  "reviewerId": 3,
  "reviewerName": "alice",
  "rating": 5,
  "date": "2026-10-13"
}
```

Response example:

```json
{
  "id": 99,
  "review": "Actually, it was even better than expected.",
  "heading": "Still loved it",
  "gameId": 12,
  "reviewerId": 3,
  "reviewerName": "alice",
  "rating": 5,
  "date": "2026-10-13"
}
```

### `DELETE /api/v1/reviews/{review_id}`

Delete a review by ID.

Response:

- Status: `200 OK`
- Body: none (`void`)

---

## 4) User Service

### 4.1 Users

Base path: `/api/v1/users`

#### `GET /api/v1/users/{user_id}`

Fetch a single user by ID.

Response example:

```json
{
  "id": 3,
  "userId": 3,
  "email": "alice@example.com",
  "username": "alice",
  "role": "USER",
  "address": {
    "id": 10,
    "userId": 3,
    "street": "Main Street 12",
    "zipCode": "1000",
    "city": "Brussels",
    "country": "Belgium"
  },
  "profile": {
    "id": 9,
    "userId": 3,
    "firstName": "Alice",
    "lastName": "Smith",
    "imageUri": "https://example.com/profiles/alice.png",
    "phone": "+32470000000",
    "bio": "Gamer and reviewer.",
    "birthDate": "1998-05-21"
  }
}
```

#### `GET /api/v1/users`

List users with pagination.

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "users": [
    {
      "id": 3,
      "userId": 3,
      "email": "alice@example.com",
      "username": "alice",
      "role": "USER",
      "address": {
        "id": 10,
        "userId": 3,
        "street": "Main Street 12",
        "zipCode": "1000",
        "city": "Brussels",
        "country": "Belgium"
      },
      "profile": {
        "id": 9,
        "userId": 3,
        "firstName": "Alice",
        "lastName": "Smith",
        "imageUri": "https://example.com/profiles/alice.png",
        "phone": "+32470000000",
        "bio": "Gamer and reviewer.",
        "birthDate": "1998-05-21"
      }
    }
  ]
}
```

#### `GET /api/v1/users/{user_id}/address`

Fetch the address associated with a user.

Response example:

```json
{
  "id": 10,
  "userId": 3,
  "street": "Main Street 12",
  "zipCode": "1000",
  "city": "Brussels",
  "country": "Belgium"
}
```

#### `GET /api/v1/users/{user_id}/profile`

Fetch the profile associated with a user.

Response example:

```json
{
  "id": 9,
  "userId": 3,
  "firstName": "Alice",
  "lastName": "Smith",
  "imageUri": "https://example.com/profiles/alice.png",
  "phone": "+32470000000",
  "bio": "Gamer and reviewer.",
  "birthDate": "1998-05-21"
}
```

### 4.2 Profiles

Base path: `/api/v1/profiles`

#### `GET /api/v1/profiles/{profile_id}`

Fetch a profile by ID.

Response example:

```json
{
  "id": 9,
  "userId": 3,
  "firstName": "Alice",
  "lastName": "Smith",
  "imageUri": "https://example.com/profiles/alice.png",
  "phone": "+32470000000",
  "bio": "Gamer and reviewer.",
  "birthDate": "1998-05-21"
}
```

#### `GET /api/v1/profiles`

List profiles with pagination.

Response example:

```json
{
  "pageNumber": 0,
  "pageSize": 15,
  "profiles": [
    {
      "id": 9,
      "userId": 3,
      "firstName": "Alice",
      "lastName": "Smith",
      "imageUri": "https://example.com/profiles/alice.png",
      "phone": "+32470000000",
      "bio": "Gamer and reviewer.",
      "birthDate": "1998-05-21"
    }
  ]
}
```

#### `PUT /api/v1/profiles`

Update an existing profile.

Request body:

```json
{
  "id": 9,
  "userId": 3,
  "firstName": "Alice",
  "lastName": "Smith",
  "imageUri": "https://example.com/profiles/alice-new.png",
  "phone": "+32470000000",
  "bio": "Gamer, reviewer, and streamer.",
  "birthDate": "1998-05-21"
}
```

Response example:

```json
{
  "id": 9,
  "userId": 3,
  "firstName": "Alice",
  "lastName": "Smith",
  "imageUri": "https://example.com/profiles/alice-new.png",
  "phone": "+32470000000",
  "bio": "Gamer, reviewer, and streamer.",
  "birthDate": "1998-05-21"
}
```

### 4.3 Addresses

Base path: `/api/v1/addresses`

#### `GET /api/v1/addresses/{address_id}`

Fetch an address by ID.

Response example:

```json
{
  "id": 10,
  "userId": 3,
  "street": "Main Street 12",
  "zipCode": "1000",
  "city": "Brussels",
  "country": "Belgium"
}
```

#### `PUT /api/v1/addresses`

Update an existing address.

Request body:

```json
{
  "id": 10,
  "userId": 3,
  "street": "Main Street 25",
  "zipCode": "1000",
  "city": "Brussels",
  "country": "Belgium"
}
```

Response example:

```json
{
  "id": 10,
  "userId": 3,
  "street": "Main Street 25",
  "zipCode": "1000",
  "city": "Brussels",
  "country": "Belgium"
}
```

---

## OpenAPI summary

If converted to an OpenAPI document, the root structure would roughly look like this:

```yaml
openapi: 3.0.3
info:
  title: Catalog Microservices API
  version: 1.0.0
servers:
  - url: http://localhost:8080
paths:
  /api/v1/auth/signup:
    post:
      summary: Register a new user
  /api/v1/games:
    get:
      summary: List games
    post:
      summary: Create a game
    put:
      summary: Update a game
  /api/v1/games/{game_id}:
    get:
      summary: Get a game by ID
  /api/v1/reviews:
    get:
      summary: List reviews
    post:
      summary: Create a review
    put:
      summary: Update a review
  /api/v1/users:
    get:
      summary: List users
  /api/v1/users/{user_id}/profile:
    get:
      summary: Get user profile
```

This is a close representation of the actual controller structure in the repository, while keeping example payloads aligned with the DTO records used by the services.
