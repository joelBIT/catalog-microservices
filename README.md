# The 8-bit Catalog microservices backend

Backend for the 8-bit Catalog where a microservices architecture is used. A list of the services that constitutes the application can be found further down. A Config Server is used as a centralized point from where the services retrieves their configurations when deploying. The config files that the config server itself reads upon request are located in a specific GitHub repository. An API Gateway handles all incoming requests and routes them to other services. The gateway includes a circuit breaker that informs clients if a service is temporarily down or slow.

<br>

## The Phantom Pattern

The front-end only ever sees the opaque token. The gateway introspects it, swaps it for a short-lived JWT, and forwards that JWT to the internal services. The client never receives, stores, or decodes a JWT, so the front-end is just an ordinary client of a Bearer-token API.

<pre>
Frontend ──(Bearer opaque)──▶ Gateway ──introspect──▶ auth-service  
                                 │  
                                 └──(Bearer JWT)──▶ user-service, ...
</pre>

<br>

## Microservices

This document summarizes the endpoints defined in the repository's `@RestController` classes. Each service exposes its own base path, so the routes below are relative to that service's host and port. If you are interested in a more detailed description about the endpoints you can look in the [REST_API_ENDPOINTS](REST_API_ENDPOINTS.md) file.

<br>

[![Game Service](https://github.com/joelBIT/catalog-microservices/actions/workflows/game-service.yml/badge.svg)](https://github.com/joelBIT/catalog-microservices/actions/workflows/game-service.yml)  
The Game Service have endpoints for games, developers, categories, publishers, and favourites. 
<br>

### Games

Base path: `/api/v1/games`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/games` | List games with pagination (`pageNumber`, `pageSize`). |
| `POST` | `/api/v1/games` | Create a new game. |
| `PUT` | `/api/v1/games` | Update an existing game. |
| `GET` | `/api/v1/games/{game_id}` | Fetch a single game by ID. |

<br>

### Developers

Base path: `/api/v1/developers`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/developers` | List all known developers. |
| `GET` | `/api/v1/developers/{developer_name}/games` | List games for a specific developer. |

<br>

### Categories

Base path: `/api/v1/categories`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/categories` | List all categories. |
| `GET` | `/api/v1/categories/{category}/games` | List games in a specific category. |

<br>

### Publishers

Base path: `/api/v1/publishers`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/publishers` | List all publishers. |
| `GET` | `/api/v1/publishers/{publisher_name}/games` | List games for a specific publisher. |

<br>

### Favourites

Base path: `/api/v1/favourites`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/favourites/{favourite_id}` | Fetch a single favourite entry by ID. |
| `GET` | `/api/v1/favourites/user/{user_id}` | List favourites for a specific user. |
| `POST` | `/api/v1/favourites` | Add a game to a user's favourites. |
| `DELETE` | `/api/v1/favourites/{favourite_id}` | Remove a favourite by ID. |

<br><br>

[![Review Service CI](https://github.com/joelBIT/catalog-microservices/actions/workflows/review-service.yaml/badge.svg)](https://github.com/joelBIT/catalog-microservices/actions/workflows/review-service.yaml)

Base path: `/api/v1/reviews`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/reviews/{review_id}` | Fetch a review by ID. |
| `GET` | `/api/v1/reviews` | List reviews with pagination (`pageNumber`, `pageSize`). |
| `GET` | `/api/v1/reviews/user/{user_id}` | List reviews created by a specific user. |
| `GET` | `/api/v1/reviews/game/{game_id}` | List reviews for a specific game. |
| `POST` | `/api/v1/reviews` | Create a new review. |
| `PUT` | `/api/v1/reviews` | Update an existing review. |
| `DELETE` | `/api/v1/reviews/{review_id}` | Delete a review by ID. |

<br><br>

[![User Service tests](https://github.com/joelBIT/catalog-microservices/actions/workflows/user-service.yaml/badge.svg)](https://github.com/joelBIT/catalog-microservices/actions/workflows/user-service.yaml)  
The User Service have endpoints for users, profiles, and addresses. 
<br>

### Users

Base path: `/api/v1/users`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/users/{user_id}` | Fetch a user by ID. |
| `GET` | `/api/v1/users` | List users with pagination (`pageNumber`, `pageSize`). |
| `GET` | `/api/v1/users/{user_id}/address` | Fetch the address associated with a user. |
| `GET` | `/api/v1/users/{user_id}/profile` | Fetch the profile associated with a user. |

<br>

### Profiles

Base path: `/api/v1/profiles`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/profiles/{profile_id}` | Fetch a profile by ID. |
| `GET` | `/api/v1/profiles` | List profiles with pagination (`pageNumber`, `pageSize`). |
| `PUT` | `/api/v1/profiles` | Update an existing profile. |

> Note: Profiles are created automatically when a new user is created, so there is no `POST` endpoint for profiles.

<br>

### Addresses

Base path: `/api/v1/addresses`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/addresses/{address_id}` | Fetch an address by ID. |
| `PUT` | `/api/v1/addresses` | Update an existing address. |

> Note: Addresses are created automatically when a new user is created, so there is no `POST` endpoint for addresses.

<br><br>

[![Auth Service CI](https://github.com/joelBIT/catalog-microservices/actions/workflows/auth-service.yml/badge.svg)](https://github.com/joelBIT/catalog-microservices/actions/workflows/auth-service.yml)

Base path: `/api/v1/auth`

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/auth/signup` | Register a new user. |
| `POST` | `/api/v1/auth/signin` | Sign in an existing user. |
| `PUT` | `/api/v1/auth/password` | Change a user's password. |
| `PUT` | `/api/v1/auth/email` | Change a user's email address. |
| `PUT` | `/api/v1/auth/username` | Change a user's username. |
