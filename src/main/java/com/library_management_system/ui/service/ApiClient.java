package com.library_management_system.ui.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.library_management_system.ui.model.Book;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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

        Map<String, String> requestBody = Map.of(
                "username", username,
                "email", email,
                "password", password
        );
        String jsonBody = gson.toJson(requestBody);

        HttpRequest request = createRequestBuilder(BASE_URL + "/auth/registerNormalUser")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        sendAsync(request, callback, onError);
    }

    public void login(String email, String password,
                      Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {

        Map<String, String> requestBody = Map.of(
                "email", email,   // ⚡ Must match backend DTO
                "password", password
        );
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

    // --- Books API ---

    public void getAllBooks(Consumer<List<Book>> callback, Consumer<Exception> onError) {
        HttpRequest request = createRequestBuilder(BASE_URL + "/api/books/getallbooks")
                .GET()
                .build();

        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                List<Book> books = gson.fromJson(response.body(), new TypeToken<List<Book>>() {}.getType());
                callback.accept(books);
            } else {
                onError.accept(new Exception("Failed to fetch books: " + response.statusCode()));
            }
        }, onError);
    }

    public void getBookById(long id, Consumer<Book> callback, Consumer<Exception> onError) {
        HttpRequest request = createRequestBuilder(BASE_URL + "/api/books/getbookbyid/" + id)
                .GET()
                .build();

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
                "title", book.getTitle(),
                "author", book.getAuthor(),
                "isbn", book.getIsbn(),
                "quantity", book.getQuantity(),
                "isAvailable", book.isAvailable()
        );
        String jsonBody = gson.toJson(requestBody);

        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/addbook")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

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
                "title", book.getTitle(),
                "author", book.getAuthor(),
                "isbn", book.getIsbn(),
                "quantity", book.getQuantity(),
                "isAvailable", book.isAvailable()
        );
        String jsonBody = gson.toJson(requestBody);

        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/update/" + book.getId())
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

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
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/deletebook/" + id)
                .DELETE()
                .build();

        sendAsync(request, callback, onError);
    }

    // --- Borrow Records API ---

    public void borrowBook(long bookId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/borrowTheBook/" + bookId)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        sendAsync(request, callback, onError);
    }

    public void returnBook(long borrowRecordId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/returnTheBook/" + borrowRecordId)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        sendAsync(request, callback, onError);
    }
}
