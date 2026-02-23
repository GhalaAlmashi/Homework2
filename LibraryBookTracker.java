import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LibraryBookTracker {

    public static void main(String[] args) {
        try {
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Insufficient arguments provided.");
            }

            String catalogFile = args[0];
            String operationArgument = args[1];

            if (!catalogFile.endsWith(".txt")) {
                throw new InvalidFileNameException("Invalid file name.");
            }

            File file = new File(catalogFile);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                if (!file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
            }

            List<Book> bookList = new ArrayList<>();
            Scanner scanner = new Scanner(file);
            int errorCount = 0;
            int searchResults = 0;
            int booksAdded = 0;

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                try {
                    String[] parts = line.split(":");
                    if (parts.length != 4) {
                        throw new MalformedBookEntryException("Line does not have 4 fields.");
                    }

                    String title = parts[0];
                    String author = parts[1];
                    String ISBN = parts[2];
                    String copiesStr = parts[3];

                    if (title.isEmpty() || author.isEmpty()) {
                        throw new MalformedBookEntryException("Title or Author is empty.");
                    }
                    if (!ISBN.matches("\\d{13}")) {
                        throw new InvalidISBNException("ISBN is invalid.");
                    }
                    if (!copiesStr.matches("\\d+") || Integer.parseInt(copiesStr) <= 0) {
                        throw new MalformedBookEntryException("Copies is invalid.");
                    }

                    for (Book b : bookList) {
                        if (b.isbn.equals(ISBN)) {
                            throw new DuplicateISBNException("Duplicate ISBN detected.");
                        }
                    }

                    int copies = Integer.parseInt(copiesStr);
                    Book book = new Book(title, author, ISBN, copies);
                    bookList.add(book);

                } catch (BookCatalogException e) {
                    logError(line, e);
                    errorCount++;
                }
            }
            scanner.close();

            if (operationArgument.matches("\\d{13}")) {
                searchResults = searchByISBN(bookList, operationArgument);
            } else if (operationArgument.contains(":")) {
                String[] parts = operationArgument.split(":");
                String title = parts[0];
                String author = parts[1];
                String ISBN = parts[2];
                String copiesStr = parts[3];
                int copies = Integer.parseInt(copiesStr);
                Book book = new Book(title, author, ISBN, copies);
                bookList.add(book);
                System.out.printf("%-30s %-20s %-15s %-5d%n",
                        book.title,
                        book.author,
                        book.isbn,
                        book.copies);
                booksAdded++;
            } else {
                searchResults = searchByTitle(bookList, operationArgument);
            }

            System.out.println("Number of valid records processed from the catalog file: " + bookList.size());
            System.out.println("Number of search results: " + searchResults);
            System.out.println("Number of books added: " + booksAdded);
            System.out.println("Number of errors encountered: " + errorCount);

        } catch (InsufficientArgumentsException | InvalidFileNameException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("An error occurred while creating the file.");
        } finally {
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    private static void logError(String line, Exception e) {
        try {
            FileWriter fw = new FileWriter("errors.log", true);
            BufferedWriter bw = new BufferedWriter(fw);
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            String logLine = "[" + now.format(formatter) + "] INVALID LINE: \"" + line + "\" - "
                    + e.getClass().getSimpleName() + ": " + e.getMessage();
            bw.write(logLine);
            bw.newLine();
            bw.close();
        } catch (IOException ex) {
            System.out.println("Error writing to log file.");
        }
    } // This method was implemented with AI assistance due to lack of clear sources
      // explaining the required syntax.

    public static int searchByISBN(List<Book> books, String ISBN) {
        for (Book book : books) {
            if (book.isbn.equals(ISBN)) {
                System.out.printf("%-30s %-20s %-15s %-5d%n",
                        book.title,
                        book.author,
                        book.isbn,
                        book.copies);
                return 1;
            }
        }
        System.out.println("No book found with ISBN: " + ISBN);
        return 0;
    }

    public static int searchByTitle(List<Book> books, String keyword) {
        int count = 0;
        for (Book book : books) {
            if (book.title.toLowerCase().contains(keyword.toLowerCase())) {
                System.out.printf("%-30s %-20s %-15s %-5d%n",
                        book.title,
                        book.author,
                        book.isbn,
                        book.copies);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No books found with title containing: " + keyword);
        }
        return count;
    }
}
