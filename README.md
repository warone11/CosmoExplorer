# CosmoExplorer
Web application in springboot for managing NASA photos and cheking the weather.

## Installation - backend
1. Clone the repository
2. Create a database
3. Get the NASA API key
4. Open the editor with the folder ```server``` as *root*.
5. Run the application
6. Input the values requested in the terminal to generate the ```application.properties```, after that the application will run
7. Execute this MySQL code:

```USE insert your db_name here;```

```ALTER TABLE favorite MODIFY explanation TEXT NOT NULL;```

```ALTER TABLE favorite MODIFY url VARCHAR(1024) NOT NULL;```

## Installation - frontend
1. Install **node.js** and configure it properly
2. Check with ```npm -v``` that node is installed
3. Open a second window with the folder ```client``` as *root*
4. Execute ```npm install```
5. Execute ```npm run dev```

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
- ```GET /api/auth/forgot-password``` Sends an email to the user with a link to reset the password
- ```POST /api/auth/reset-password``` Resets the password of a user
- ```GET /api/auth/confirm``` Confirms the account of a user
### Nasa
- ```GET /api/nasa/apod/{date}``` Gets a photo of the day by date
- ```GET /api/nasa/apod``` Gets the latest photo of the day
- ```GET /api/nasa/apod/list?page=1&count=10``` Gets a list of photos of the day
- ```GET /api/nasa/apod/range?startDate=...&endDate=...``` Gets a list of photos of the day between two dates
- ```GET /api/nasa/apod/random?count=5``` Gets a random list of photos of the day

### Weather
- ```GET /api/weather?latitude=...&longitude=...&timezone``` Gets the current weather of a location and ajusted to timezone

### Summary Reports

- ```POST /api/reports/summary/send``` Sends a summary report to the user with the last 7 days of activity