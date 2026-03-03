package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class AddBookDialogFragment extends DialogFragment {

    private EditText etTitle, etAuthor, etGenre, etDescription, etComment;
    private RatingBar ratingBar;
    private Button btnSave, btnCancel;
    private AppDatabase database;
    private int userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_add_book, container, false);

        if (getActivity() != null) {
            database = AppDatabase.getInstance(requireContext());
            userId = requireActivity().getSharedPreferences("BookwormPrefs", 0).getInt("userId", -1);
        }

        initViews(view);

        return view;
    }

    private void initViews(View view) {
        etTitle = view.findViewById(R.id.etTitle);
        etAuthor = view.findViewById(R.id.etAuthor);
        etGenre = view.findViewById(R.id.etGenre);
        etDescription = view.findViewById(R.id.etDescription);
        etComment = view.findViewById(R.id.etComment);
        ratingBar = view.findViewById(R.id.ratingBar);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnSave.setOnClickListener(v -> saveBook());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String comment = etComment.getText().toString().trim();
        int rating = (int) ratingBar.getRating();

        if (title.isEmpty() || author.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, заполните название и автора", Toast.LENGTH_SHORT).show();
            return;
        }

        Book book = new Book();
        book.setBookData(title, author, genre, description, comment, rating, userId);

        new Thread(() -> {
            database.bookDao().insert(book);

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Книга добавлена!", Toast.LENGTH_SHORT).show();

                    // Обновляем список в BooksFragment
                    if (getTargetFragment() instanceof BooksFragment) {
                        ((BooksFragment) getTargetFragment()).onResume();
                    }

                    dismiss();
                });
            }
        }).start();
    }
}