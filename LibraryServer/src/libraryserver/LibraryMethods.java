/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package libraryserver;

import java.util.*;
import java.util.ArrayList;


/**
 *
 * @author sambo
 */
public class LibraryMethods {

    //iniatilises the ArrayList
    private final ArrayList<BorrowClass> records = new ArrayList<>();

    //BORROW Method
    public synchronized String borrowBook(String name, String date, String book) throws InvalidCommandException {

    if (name.isEmpty())
        throw new InvalidCommandException("borrower name cannot be blank");
    if (book.isEmpty())
        throw new InvalidCommandException("book title cannot be blank");
    if (date.isEmpty())
        throw new InvalidCommandException("date cannot be blank");

    for (BorrowClass r : records) {
        if (r.name.equals(name) && r.book.equals(book)) {
            throw new InvalidCommandException("borrower '" + name + "' already holds '" + book + "'");
        }
    }

    records.add(new BorrowClass(name, date, book));
    return "You have borrowed " + book;
}


    //RETURN Method
    public synchronized String returnBook(String name, String date, String book) throws InvalidCommandException {

    if (name.isEmpty())
        throw new InvalidCommandException("borrower name cannot be blank");
    if (book.isEmpty())
        throw new InvalidCommandException("book title cannot be blank");
    if (date.isEmpty())
        throw new InvalidCommandException("date cannot be blank");

    for (int i = 0; i < records.size(); i++) {
        BorrowClass r = records.get(i);
        if (r.name.equals(name) && r.book.equals(book) && r.date.equals(date)) {
            records.remove(i);
            return "You have returned " + book;
        }
    }

    throw new InvalidCommandException("borrower '" + name + "' does not currently hold '" + book + "'");
}


    //LIST Method
   public synchronized String listBooks(String name) throws InvalidCommandException {
    if (name.isEmpty())
        throw new InvalidCommandException("borrower name cannot be blank");

    return formatList(name);
}


    //Formats the response
    private String formatList(String name) {
    StringBuilder sb = new StringBuilder();
    boolean found = false;

    for (BorrowClass r : records) {
        if (r.name.equals(name)) {
            found = true;
            sb.append(r.book).append("; ");
        }
    }

    // If user has no books, return required message
    if (!found) {
        return "You have no books borrowed";
    }

    // Remove "; "
    String books = sb.toString().trim();
    if (books.endsWith(";")) {
        books = books.substring(0, books.length() - 1);
    }

    return name + " currently has: " + books;
}
    
    
}