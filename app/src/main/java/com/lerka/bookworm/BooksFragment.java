package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BooksFragment extends Fragment {

    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private List<Book> bookList;
    private AppDatabase database;
    private int userId;
    private Button btnAddBook;
    private EditText etSearch;
    private ImageButton btnSearch;
    // УДАЛЕНО: private Spinner spinnerSort;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_books, container, false);

        // Инициализация базы данных
        if (getActivity() != null) {
            database = AppDatabase.getInstance(requireContext());
            userId = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("userId", -1);
        }

        initViews(view);
        setupRecyclerView();
        loadBooks();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewBooks);
        btnAddBook = view.findViewById(R.id.btnAddBook);
        etSearch = view.findViewById(R.id.etSearch);
        btnSearch = view.findViewById(R.id.btnSearch);
        // УДАЛЕНО: spinnerSort = view.findViewById(R.id.spinnerSort);

        btnAddBook.setOnClickListener(v -> {
            AddBookDialogFragment dialog = new AddBookDialogFragment();
            dialog.setTargetFragment(this, 1);
            dialog.show(getParentFragmentManager(), "add_book_dialog");
        });

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                searchBooks(query);
            } else {
                loadBooks();
            }
        });

        // УДАЛЕНО: setupSpinner();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(bookList, requireContext(), database);
        recyclerView.setAdapter(bookAdapter);
    }

    // УДАЛЕН МЕТОД setupSpinner()

    private void loadBooks() {
        if (database == null || userId == -1) return;

        new Thread(() -> {
            try {
                List<Book> books = database.bookDao().getBooksByUser(userId);

                if (getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        bookList.clear();
                        bookList.addAll(books);
                        bookAdapter.notifyDataSetChanged();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void searchBooks(String query) {
        if (database == null || userId == -1) return;

        new Thread(() -> {
            try {
                List<Book> searchResults = database.bookDao().searchBooks(userId, "%" + query + "%");

                if (getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        bookAdapter.updateBooks(searchResults);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBooks();
    }
}