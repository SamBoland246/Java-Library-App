/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package libraryserver;

/**
 *
 * @author sambo
 */
public class BorrowClass {
    public String name;
    public String date;
    public String book;

    public BorrowClass(String name, String date, String book) {
        this.name = name;
        this.date = date;
        this.book = book;
    }

    @Override
    public String toString() {
        return name + "; " + date + "; " + book;
    }
}
