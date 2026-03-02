package com.lerka.bookworm;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;

public class BookDetailsDialogFragment extends DialogFragment {

    private static final String ARG_TITLE = "title";
    private static final String ARG_AUTHOR = "author";
    private static final String ARG_DESCRIPTION = "description";
    private static final String ARG_COMMENT = "comment";
    private static final String ARG_RATING = "rating";

    private TextView tvTitle, tvAuthor, tvDescription, tvComment;
    private RatingBar ratingBar;

    public static BookDetailsDialogFragment newInstance(String title, String author,
                                                        String description, String comment) {
        return newInstance(title, author, description, comment, 0);
    }

    public static BookDetailsDialogFragment newInstance(String title, String author,
                                                        String description, String comment,
                                                        int rating) {
        BookDetailsDialogFragment fragment = new BookDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_AUTHOR, author);
        args.putString(ARG_DESCRIPTION, description);
        args.putString(ARG_COMMENT, comment);
        args.putInt(ARG_RATING, rating);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // ИСПРАВЛЕННЫЙ ID ЛАЙАУТА
        View view = inflater.inflate(R.layout.dialog_book_details, container, false);

        initViews(view);  // ПЕРЕДАЕМ VIEW В МЕТОД
        loadBookData();

        return view;
    }

    private void initViews(View view) {  // ДОБАВЬТЕ ПАРАМЕТР VIEW
        tvTitle = view.findViewById(R.id.tvTitle);
        tvAuthor = view.findViewById(R.id.tvAuthor);
        tvDescription = view.findViewById(R.id.tvDescription);
        tvComment = view.findViewById(R.id.tvComment);
        ratingBar = view.findViewById(R.id.ratingBar);

        // Сделать рейтинг только для чтения
        ratingBar.setIsIndicator(true);
    }

    private void loadBookData() {
        Bundle args = getArguments();
        if (args != null) {
            tvTitle.setText(args.getString(ARG_TITLE, ""));
            tvAuthor.setText(args.getString(ARG_AUTHOR, ""));
            tvDescription.setText(args.getString(ARG_DESCRIPTION, ""));
            tvComment.setText(args.getString(ARG_COMMENT, ""));
            ratingBar.setRating(args.getInt(ARG_RATING, 0));

            // Если описание пустое, скрываем раздел
            if (args.getString(ARG_DESCRIPTION, "").isEmpty()) {
                View descriptionLabel = getView().findViewById(R.id.tvDescriptionLabel);
                if (descriptionLabel != null) {
                    descriptionLabel.setVisibility(View.GONE);
                }
                tvDescription.setVisibility(View.GONE);
            }

            // Если комментарий пустой, скрываем раздел
            if (args.getString(ARG_COMMENT, "").isEmpty()) {
                View commentLabel = getView().findViewById(R.id.tvCommentLabel);
                if (commentLabel != null) {
                    commentLabel.setVisibility(View.GONE);
                }
                tvComment.setVisibility(View.GONE);
            }
        }
    }
}