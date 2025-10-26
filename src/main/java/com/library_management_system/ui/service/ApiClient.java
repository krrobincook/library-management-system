package com.library_management_system.ui.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.library_management_system.ui.model.Book;
// Removed: import com.library_management_system.ui.model.LoginResponse;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Handles all HTTP communication with the backend API.
 * Uses SwingWorker to perform network operations off the main UI thread.
 */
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

    // --- Authentication ---

    /**
     * Executes a network call in the background using SwingWorker.
     *
     * @param request    The HttpRequest to send.
     * @param callback   Consumer to handle the successful HttpResponse.
     * @param onError    Consumer to handle any exceptions.
     */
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

    /**
     * Creates a basic HttpRequest.Builder with common headers.
     *
     * @param url The full URL for the request.
     * @return A pre-configured HttpRequest.Builder.
     */
    private HttpRequest.Builder createRequestBuilder(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10));
    }

    /**
     * Creates a protected HttpRequest.Builder (includes Auth token).
     *
     * @param url The full URL for the request.
     * @return A pre-configured builder with the Authorization header.
     */
    private HttpRequest.Builder createProtectedRequestBuilder(String url) {
        String token = AuthService.getInstance().getToken();
        return createRequestBuilder(url)
                .header("Authorization", "Bearer " + token);
    }

    /**
     * Registers a new normal user.
     * Corresponds to: POST /auth/registerNormalUser
     */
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

    /**
     * Logs in a user.
     * Corresponds to: POST /auth/login
     */
    public void login(String username, String password,
                      Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {

        Map<String, String> requestBody = Map.of("username", username, "password", password);
        String jsonBody = gson.toJson(requestBody);

        HttpRequest request = createRequestBuilder(BASE_URL + "/auth/login")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        sendAsync(request, response -> {
            if (response.statusCode() == 200) {
                // Pass the raw response back. The caller (LoginFrame) will parse it.
                callback.accept(response);
            } else {
                onError.accept(new Exception("Login failed with status: " + response.statusCode()));
            }
        }, onError);
    }

    // --- Books API ---

    /**
     * Gets all books.
     * Corresponds to: GET /api/books/getallbooks
     */
    public void getAllBooks(Consumer<List<Book>> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - Doc says this is public, but flow control says "treat as protected".
        // Confirm if this endpoint requires authentication. Assuming protected for safety.
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/getallbooks")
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

    /**
     * Gets a single book by its ID.
     * Corresponds to: GET /api/books/getbookbyid/{id}
     */
    public void getBookById(long id, Consumer<Book> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - Confirm if this is protected. Assuming protected.
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/getbookbyid/" + id)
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

    /**
     * Adds a new book (Admin only).
     * Corresponds to: POST /api/books/addbook
     */
    public void addBook(Book book, Consumer<Book> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - The frontend Book model has a 'description' field,
        // but the API docs for this endpoint do not. The 'description' is NOT being sent.
        // Please update the backend to accept 'description' if it's required.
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
            if (response.statusCode() == 200 || response.statusCode() == 201) { // 201 = Created
                Book newBook = gson.fromJson(response.body(), Book.class);
                callback.accept(newBook);
            } else {
                onError.accept(new Exception("Failed to add book: " + response.statusCode()));
            }
        }, onError);
    }

    /**
     * Updates an existing book (Admin only).
     * Corresponds to: PUT /api/books/update/{id}
     */
    public void updateBook(Book book, Consumer<Book> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - Same as addBook, 'description' is not being sent.
        // Please update this endpoint to accept 'description' if needed.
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

    /**
     * Deletes a book (Admin only).
     * Corresponds to: DELETE /api/books/deletebook/{id}
     */
    public void deleteBook(long id, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/api/books/deletebook/" + id)
                .DELETE()
                .build();

        sendAsync(request, callback, onError); // Just pass the raw response
    }

    // --- Borrow Records API ---

    /**
     * Borrows a book.
     * Corresponds to: POST /issuerecords/borrowTheBook/{bookId}
     */
    public void borrowBook(long bookId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - Docs show BorrowRecord in response, but this example
        // just passes the raw response. Confirm expected JSON response for success.
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/borrowTheBook/" + bookId)
                .POST(HttpRequest.BodyPublishers.noBody()) // Assuming no body needed
                .build();

        sendAsync(request, callback, onError);
    }

    /**
     * Returns a book.
     * Corresponds to: POST /issuerecords/returnTheBook/{borrowRecordId}
     */
    public void returnBook(long borrowRecordId, Consumer<HttpResponse<String>> callback, Consumer<Exception> onError) {
        // TODO: Backend Dev - Confirm expected JSON response for success.
        HttpRequest request = createProtectedRequestBuilder(BASE_URL + "/issuerecords/returnTheBook/" + borrowRecordId)
                .POST(HttpRequest.BodyPublishers.noBody()) // Assuming no body needed
                .build();

        sendAsync(request, callback, onError);
    }

    // TODO: Backend Dev - The docs mention a "User Borrow List"
    // but there is no endpoint defined for it. Please provide an endpoint like:
    // GET /issuerecords/myborrows
}

