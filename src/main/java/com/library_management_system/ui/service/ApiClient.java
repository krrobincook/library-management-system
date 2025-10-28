package com.library_management_system.ui.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.library_management_system.ui.model.Book;
import com.library_management_system.ui.model.BorrowRecord;
import com.library_management_system.ui.model.User;

import javax.swing.*;
import java.net.URI;
import java.net.URLEncoder; // ✅ ADD THIS IMPORT
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets; // ✅ ADD THIS IMPORT
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080";
    private final HttpClient client;
    private final Gson gson;

    public ApiClient() {
        this.client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();
    }

    private void sendAsync(HttpRequest request, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        new SwingWorker<HttpResponse<String>, Void>() {
            @Override
            protected HttpResponse<String> doInBackground() throws Exception {
                return client.send(request, HttpResponse.BodyHandlers.ofString());
            }

            @Override
            protected void done() {
                try {
                    HttpResponse<String> response = get();
                    callback.accept(response);
                } catch (Exception e) {
                    onError.accept(e);
                }
            }
        }.execute();
    }

    private HttpRequest.Builder createRequestBuilder(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10));
    }

    private HttpRequest.Builder createProtectedRequestBuilder(String url) {
        String token = AuthService.getInstance().getToken();
        HttpRequest.Builder builder = createRequestBuilder(url);
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    // --- Authentication ---
    public void registerUser(String username, String email, String password,
                             Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        Map<String, String> requestBody = Map.of("username", username, "email", email, "password", password);
        String jsonBody = gson.toJson(requestBody);
        HttpRequest request = createRequestBuilder(BASE_URL + "/auth/registerNormalUser")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        sendAsync(request, callback, onError);
    }

    public void login(String email, String password,
                      Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        Map<String, String> requestBody = Map.of("email", email, "password", password);
        String jsonBody = gson.toJson(requestBody);
        HttpRequest request = createRequestBuilder(BASE_URL + "/auth/login")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                callback.accept(response);
            } else {
                onError.accept(new Exception("Login failed with status: " + response.statusCode()));
            }
        }, onError);
    }

    // --- Search ---
    public void searchBooks(String title, Consumer<List<Book>> callback, Consumer<Exception> onError) {
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
        String url = BASE_URL + "/api/books/search?title=" + encodedTitle;
        HttpRequest request = createRequestBuilder(url).GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                try {
                    List<Book> books = gson.fromJson(response.body(), new TypeToken<List<Book>>() {}.getType());
                    callback.accept(books);
                } catch (Exception e) {
                    onError.accept(e);
                }
            } else {
                onError.accept(new Exception("Search failed with status: " + response.statusCode()));
            }
        }, onError);
    }

    // --- Admin ---
    public void promoteUserToAdmin(long userId, Consumer<User> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/admin/users/promote/" + userId)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                try {
                    User updatedUser = gson.fromJson(response.body(), User.class);
                    callback.accept(updatedUser);
                } catch (Exception e) {
                    onError.accept(e);
                }
            } else {
                onError.accept(new Exception("Failed to promote user: " + response.body()));
            }
        }, onError);
    }

    public void getAllUsers(Consumer<List<User>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/admin/users/all").GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                try {
                    List<User> users = gson.fromJson(response.body(), new TypeToken<List<User>>() {}.getType());
                    callback.accept(users);
                } catch (Exception e) {
                    onError.accept(e);
                }
            } else {
                onError.accept(new Exception("Failed to fetch users (Status: " + response.statusCode() + ")"));
            }
        }, onError);
    }

    // --- Books API ---
    public void getAllBooks(Consumer<List<Book>> callback, Consumer<Exception> onError) {
        HttpRequest request = createRequestBuilder(BASE_URL + "/api/books/getallbooks").GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                try {
                    List<Book> books = gson.fromJson(response.body(), new TypeToken<List<Book>>() {}.getType());
                    callback.accept(books);
                } catch (Exception e) {
                    onError.accept(e);
                }
            } else {
                onError.accept(new Exception("Failed to fetch books: " + response.statusCode()));
            }
        }, onError);
    }

    public void getBookById(long id, Consumer<Book> callback, Consumer<Exception> onError) {
        HttpRequest request = createRequestBuilder(BASE_URL + "/api/books/getbookbyid/" + id).GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                Book book = gson.fromJson(response.body(), Book.class);
                callback.accept(book);
            } else {
                onError.accept(new Exception("Failed to fetch book: " + response.statusCode()));
            }
        }, onError);
    }

    public void addBook(Book book, Consumer<Book> callback, Consumer<Exception> onError) {
        Map<String, Object> requestBody = Map.of(
                "title", book.getTitle(), "author", book.getAuthor(), "isbn", book.getIsbn(),
                "quantity", book.getQuantity(), "description", book.getDescription(), "isAvailable", book.isAvailable()
        );
        String jsonBody = gson.toJson(requestBody);
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/addbook")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                Book newBook = gson.fromJson(response.body(), Book.class);
                callback.accept(newBook);
            } else {
                onError.accept(new Exception("Failed to add book: " + response.statusCode()));
            }
        }, onError);
    }

    public void updateBook(Book book, Consumer<Book> callback, Consumer<Exception> onError) {
        Map<String, Object> requestBody = Map.of(
                "title", book.getTitle(), "author", book.getAuthor(), "isbn", book.getIsbn(),
                "quantity", book.getQuantity(), "description", book.getDescription(), "isAvailable", book.isAvailable()
        );
        String jsonBody = gson.toJson(requestBody);
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/update/" + book.getId())
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody)).build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                Book updatedBook = gson.fromJson(response.body(), Book.class);
                callback.accept(updatedBook);
            } else {
                onError.accept(new Exception("Failed to update book: " + response.statusCode()));
            }
        }, onError);
    }

    public void deleteBook(long id, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/deletebook/" + id).DELETE().build();
        sendAsync(request, callback, onError);
    }

    // --- Borrow Records API ---
    public void getUserBorrowedBooks(Consumer<List<BorrowRecord>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/userborrowed").GET().build();
        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                try {
                    List<BorrowRecord> records = gson.fromJson(response.body(), new TypeToken<List<BorrowRecord>>() {}.getType());
                    callback.accept(records);
                } catch (Exception e) {
                    onError.accept(e);
                }
            } else {
                onError.accept(new Exception("Failed to fetch borrowed books: " + response.statusCode()));
            }
        }, onError);
    }

    public void borrowBook(long bookId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/borrowTheBook/" + bookId)
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        sendAsync(request, callback, onError);
    }

    public void returnBook(long borrowRecordId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/returnTheBook/" + borrowRecordId)
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        sendAsync(request, callback, onError);
    }
}