package com.library;

import java.sql.SQLException;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("     KÜTÜPHANE YÖNETİM SİSTEMİ");
            System.out.println("================================");
            System.out.println("1 - Kitapları Listele");
            System.out.println("2 - Kitap Ekle");
            System.out.println("3 - Kitap Sil");
            System.out.println("4 - Kitap Güncelle");
            System.out.println("5 - Kitap Ara");
            System.out.println("6 - Üyeleri Listele");
            System.out.println("7 - Üye Ekle");
            System.out.println("8 - Üye Sil");
            System.out.println("9 - Üye Güncelle");
            System.out.println("10 - Kitap Ödünç Ver");
            System.out.println("11 - Kitap İade Et");
            System.out.println("12 - Aktif Ödünçleri Listele");
            System.out.println("13 - Geciken Kitapları Listele");
            System.out.println("14 - Ödünç ve İade Geçmişi");
            System.out.println("0 - Çıkış");
            System.out.println("================================");
            System.out.print("Seçiminiz: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());

            } catch (NumberFormatException e) {
                System.out.println("Lütfen geçerli bir sayı girin.");
                choice = -1;
                continue;
            }

            try {

                switch (choice) {

                    case 1:
                        BookDAO.listBooks();
                        break;

                    case 2:
                        System.out.print("Kitap adı: ");
                        String title = scanner.nextLine();

                        System.out.print("Yazar: ");
                        String author = scanner.nextLine();

                        System.out.print("ISBN: ");
                        String isbn = scanner.nextLine();

                        System.out.print("Kategori: ");
                        String category = scanner.nextLine();

                        System.out.print("Basım yılı: ");
                        int year = Integer.parseInt(scanner.nextLine());

                        BookDAO.addBook(
                                title, author, isbn, category, year
                        );
                        break;

                    case 3:
                        System.out.print("Silinecek kitap ID: ");
                        int deleteId = Integer.parseInt(scanner.nextLine());

                        BookDAO.deleteBook(deleteId);
                        break;

                    case 4:
                        System.out.print("Güncellenecek kitap ID: ");
                        int updateId = Integer.parseInt(scanner.nextLine());

                        System.out.print("Yeni kitap adı: ");
                        String newTitle = scanner.nextLine();

                        System.out.print("Yeni yazar: ");
                        String newAuthor = scanner.nextLine();

                        System.out.print("Yeni ISBN: ");
                        String newIsbn = scanner.nextLine();

                        System.out.print("Yeni kategori: ");
                        String newCategory = scanner.nextLine();

                        System.out.print("Yeni basım yılı: ");
                        int newYear = Integer.parseInt(scanner.nextLine());

                        BookDAO.updateBook(
                                updateId,
                                newTitle,
                                newAuthor,
                                newIsbn,
                                newCategory,
                                newYear
                        );
                        break;

                    case 5:
                        System.out.print("Kitap adı veya yazar: ");
                        String keyword = scanner.nextLine();

                        BookDAO.searchBook(keyword);
                        break;
                    case 6:
                         MemberDAO.listMembers();
                         break;

                    case 7:
                          System.out.print("Ad: ");
                            String firstName = scanner.nextLine();

                            System.out.print("Soyad: ");
                            String lastName = scanner.nextLine();

                            System.out.print("E-posta: ");
                            String email = scanner.nextLine();

                            System.out.print("Telefon: ");
                            String phone = scanner.nextLine();

                            MemberDAO.addMember(firstName, lastName, email, phone);
                          break;

                    case 8:
                         System.out.print("Silinecek üyenin ID numarası: ");
                            int memberId = Integer.parseInt(scanner.nextLine());

                            MemberDAO.deleteMember(memberId);
                         break;
                    case 9:
                         System.out.print("Üye ID: ");
                            int updateMemberId = Integer.parseInt(scanner.nextLine());

                            System.out.print("Yeni ad: ");
                            String updatedFirstName = scanner.nextLine();

                            System.out.print("Yeni soyad: ");
                            String updatedLastName = scanner.nextLine();

                            System.out.print("Yeni e-posta: ");
                            String updatedEmail = scanner.nextLine();

                            System.out.print("Yeni telefon: ");
                            String updatedPhone = scanner.nextLine();

                            MemberDAO.updateMember(
                                    updateMemberId,
                                    updatedFirstName,
                                    updatedLastName,
                                    updatedEmail,
                                    updatedPhone
                            );
                            break;         

                    case 10:
                       System.out.print("Kitap ID: ");
                       int bookId = Integer.parseInt(scanner.nextLine());

                       System.out.print("Üye ID: ");
                       int borrowMemberId = Integer.parseInt(scanner.nextLine());

                       LoanDAO.borrowBook(bookId, borrowMemberId);
                       break;

                   case 11:
                       System.out.print("Ödünç kayıt ID: ");
                       int loanId = Integer.parseInt(scanner.nextLine());

                       LoanDAO.returnBook(loanId);
                       break;

                    case 12:
                       LoanDAO.listActiveLoans();
                       break;

                    case 13:
                       LoanDAO.listOverdueLoans();
                       break;  
                    case 14:
                        LoanDAO.listLoanHistory();
                       break;     
                    case 0:
                        System.out.println("Program kapatılıyor...");
                        break;

                    default:
                        System.out.println("Geçersiz seçim!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Hatalı sayı girişi!");

            } catch (SQLException e) {
                System.out.println("Veritabanı hatası: " + e.getMessage());
            }

        } while (choice != 0);

        scanner.close();
    }
}