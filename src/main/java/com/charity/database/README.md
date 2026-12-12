# SQL Server setup

1. Run `queries.sql` in SQL Server Management Studio or `sqlcmd` to create/reset
   the `CharityDB` database and its tables.
2. Configure SQL Server to accept TCP connections and SQL authentication, then
   set the connection values before starting the application:

   - `CHARITY_DB_HOST` (default: `localhost`)
   - `CHARITY_DB_PORT` (default: `1433`)
   - `CHARITY_DB_NAME` (default: `CharityDB`)
   - `CHARITY_DB_USERNAME` (default: `sa`)
   - `CHARITY_DB_PASSWORD` (required for normal SQL Server authentication)

   You can alternatively set Java system properties with the `charity.db.*`
   names used in `DBConnection`.

The schema script drops and recreates the application's tables each time it is
run, so do not run it against a database whose data you need to keep.
