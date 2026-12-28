# Production checklist

## Done
- [x] PostgreSQL datasource `java:jboss/datasources/ClinicDS` (H2 ExampleDS no longer used)
- [x] No database password in the repository
- [x] SQL logging off
- [x] Session cookie HttpOnly, 30 minute timeout
- [x] Controlled error pages

## Check on the submission machine
- [ ] `./mvnw clean package` succeeds and all tests pass
- [ ] WAR deployed on a freshly unzipped WildFly, outside IntelliJ
- [ ] Sign up, approve a doctor, add availability, book, cancel
- [ ] Data is still there after restarting WildFly

## Before real use
- [ ] Remove or change the seeded demo accounts
- [ ] HTTPS, then add `<secure>true</secure>` to the session cookie
- [ ] Limit failed logins
- [ ] Replace `hbm2ddl.auto=update` with versioned migrations
- [ ] Database backups, and a tested restore
- [ ] Secure the WildFly management interface
