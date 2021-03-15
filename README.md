Personal finance

Console tool that writes income and expenses into a SQLite file on this computer.

You can add a row, list rows, filter by month or category, delete a row, and print a balance. The top command prints the category with the largest expense in a month. Amounts look like 12.50. Dates look like 2021-02-21.

mvn -q package
java -jar target/finance-1.0.jar add out 12.50 2021-02-22 food lunch
java -jar target/finance-1.0.jar report 2021-02
java -jar target/finance-1.0.jar top 2021-02
java -jar target/finance-1.0.jar delete 1

With no arguments it opens a small menu.

For practice on this computer only. Do not put card numbers or passwords in it.
