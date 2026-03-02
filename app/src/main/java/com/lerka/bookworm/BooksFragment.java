package com.lerka.bookworm;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import java.util.List;
import java.util.ArrayList;

public class BooksFragment extends Fragment {
    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private List<Book> bookList;
    private AppDatabase database;
    private int userId;
    private Button btnAddBook;
    private EditText etSearch;
    private ImageButton btnSearch;
    private Spinner spinnerSort;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_books, container, false);

        database = AppDatabase.getInstance(requireContext());
        userId = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("userId", -1);

        initViews(view);
        loadBooks();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewBooks);
        btnAddBook = view.findViewById(R.id.btnAddBook);
        etSearch = view.findViewById(R.id.etSearch);
        btnSearch = view.findViewById(R.id.btnSearch);
        spinnerSort = view.findViewById(R.id.spinnerSort);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(bookList, getContext(), database);
        recyclerView.setAdapter(bookAdapter);

        btnAddBook.setOnClickListener(v -> {
            AddBookDialogFragment dialog = new AddBookDialogFragment();
            dialog.setTargetFragment(this, 1);
            dialog.show(getParentFragmentManager(), "add_book_dialog");
        });

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                List<Book> searchResults = database.bookDao().searchBooks(userId, "%" + query + "%");
                bookAdapter.updateBooks(searchResults);
            } else {
                loadBooks();
            }
        });
    }

    private void loadBooks() {
        bookList.clear();
        bookList.addAll(database.bookDao().getBooksByUser(userId));
        bookAdapter.notifyDataSetChanged();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBooks();
    }
}