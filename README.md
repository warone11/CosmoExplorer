# CosmoExplorer
Web application in springboot for managing NASA photos and cheking the weather.

## Installation
1. Clone the repository
2. Create a database
3. Get the NASA API key
4. Open the editor with the folder ```server``` as *root*.
5. Run the application
6. Input the values requested in the terminal to generate the ```application.properties```, after that the application will run


## End points
### Admin:
- ```GET /admin/users``` Obtains all the users
- ```GET /admin/users/{id}``` Obtains a user by id
- ```PUT /admin/users/{id}/role``` Updates the role of a user
- ```DELETE /admin/users/{id}``` Deletes a user
- ```PATCH /admin/users/{id}/status``` Updates the status of a user
- ```GET /admin/statistics``` Gets the statistics of the application
### Favorites:
- ```GET /api/favorites``` Gets the favorites of a user
- ```POST /api/favorites``` Adds a favorite to a user
- ```DELETE /api/favorites/{id}``` Deletes a favorite from a user
### Collections:
- ```GET /api/collections``` Gets all the collections from a user
- ```GET /api/collections/{id}``` Gets a collection by id
- ```POST /api/collections``` Creates a new collection
- ```PUT /api/collections/{id}``` Updates a collection
- ```DELETE /api/collections/{id}``` Deletes a collection
- ```PUT /api/collections/{id}/favorites/{favoriteId}``` Adds a favorite to a collection
- ```DELETE /api/collections/{id}/favorites/{favoriteId}``` Deletes a favorite from a collection
### Auth: 
- ```POST /api/auth/register``` Registers a new user
- ```POST /api/auth/login``` Logs in a user
- ```POST /api/auth/logout``` Logs out a user
- ```GET /api/auth/me``` Gets the current user

