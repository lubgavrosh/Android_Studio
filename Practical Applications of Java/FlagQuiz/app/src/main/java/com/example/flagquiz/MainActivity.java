package com.example.flagquiz;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int NAVY = Color.rgb(24, 35, 58);
    private static final int CORAL = Color.rgb(255, 118, 104);
    private static final int WHITE = Color.WHITE;
    private static final int TOTAL_QUESTIONS = 10;

    private LinearLayout root;
    private FlagDatabase database;
    private List<Flag> questions;
    private int questionIndex, correct, incorrect;
    private boolean answered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = new FlagDatabase(this);
        showWelcome();
    }

    private void setupRoot() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(22));
        root.setBackgroundColor(NAVY);
        setContentView(root);
    }

    private void showWelcome() {
        setupRoot();
        addSpacer(1);
        TextView title = text("FLAG QUIZ", 34, WHITE, true);
        root.addView(title, matchWrap());
        TextView subtitle = text("Test your knowledge of world flags", 17, 0xFFD8DEEA, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sub = matchWrap();
        sub.topMargin = dp(14);
        root.addView(subtitle, sub);

        TextView flag = text("🇦🇷  🇯🇵  🇺🇦", 48, WHITE, true);
        flag.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = matchWrap();
        fp.topMargin = dp(55);
        fp.bottomMargin = dp(55);
        root.addView(flag, fp);

        Button start = button("START QUIZ");
        root.addView(start, buttonParams());
        start.setOnClickListener(v -> startQuiz());
        addSpacer(1);
    }

    private void startQuiz() {
        questions = database.getAllFlags();
        if (questions.size() > TOTAL_QUESTIONS) {
            questions = new ArrayList<>(questions.subList(0, TOTAL_QUESTIONS));
        }
        questionIndex = 0;
        correct = 0;
        incorrect = 0;
        showQuestion();
    }

    private void showQuestion() {
        answered = false;
        setupRoot();

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setGravity(Gravity.CENTER);
        TextView right = text("Correct: " + correct, 17, WHITE, true);
        TextView wrong = text("Incorrect: " + incorrect, 17, WHITE, true);
        stats.addView(right, new LinearLayout.LayoutParams(0, dp(42), 1));
        stats.addView(wrong, new LinearLayout.LayoutParams(0, dp(42), 1));
        root.addView(stats, matchWrap());

        TextView progress = text("Question " + (questionIndex + 1) + " / " + questions.size(), 21, WHITE, true);
        progress.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pp = matchWrap();
        pp.topMargin = dp(26);
        pp.bottomMargin = dp(24);
        root.addView(progress, pp);

        Flag current = questions.get(questionIndex);
        TextView flag = text(current.emoji, 104, WHITE, true);
        flag.setGravity(Gravity.CENTER);
        flag.setBackground(round(WHITE, 18));
        LinearLayout.LayoutParams flagParams = new LinearLayout.LayoutParams(-1, dp(190));
        flagParams.bottomMargin = dp(26);
        root.addView(flag, flagParams);

        List<String> options = buildOptions(current.country);
        for (int i = 0; i < options.size(); i++) {
            final String answer = options.get(i);
            Button choice = button(answer);
            choice.setTextColor(CORAL);
            choice.setBackground(round(WHITE, 12));
            LinearLayout.LayoutParams cp = buttonParams();
            cp.height = dp(54);
            cp.bottomMargin = dp(9);
            root.addView(choice, cp);
            choice.setOnClickListener(v -> chooseAnswer(answer, current.country, choice));
        }

        Button next = button(questionIndex == questions.size() - 1 ? "FINISH" : "NEXT");
        LinearLayout.LayoutParams np = buttonParams();
        np.topMargin = dp(8);
        root.addView(next, np);
        next.setOnClickListener(v -> {
            if (!answered) {
                incorrect++;
                answered = true;
            }
            if (questionIndex + 1 < questions.size()) {
                questionIndex++;
                showQuestion();
            } else {
                showResult();
            }
        });
    }

    private List<String> buildOptions(String correctAnswer) {
        List<String> all = new ArrayList<>();
        for (Flag f : database.getAllFlags()) {
            if (!f.country.equals(correctAnswer)) all.add(f.country);
        }
        Collections.shuffle(all);
        List<String> result = new ArrayList<>();
        result.add(correctAnswer);
        for (int i = 0; i < 3 && i < all.size(); i++) result.add(all.get(i));
        Collections.shuffle(result);
        return result;
    }

    private void chooseAnswer(String answer, String correctAnswer, Button selected) {
        if (answered) return;
        answered = true;
        if (answer.equals(correctAnswer)) {
            correct++;
            selected.setBackground(round(0xFF3FA77A, 12));
            selected.setTextColor(WHITE);
        } else {
            incorrect++;
            selected.setBackground(round(0xFFE05B5B, 12));
            selected.setTextColor(WHITE);
        }
    }

    private void showResult() {
        setupRoot();
        TextView heading = text("YOUR RESULT", 32, WHITE, true);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading, matchWrap());

        TextView score = text(correct + " / " + questions.size(), 46, CORAL, true);
        score.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = matchWrap();
        sp.topMargin = dp(28);
        sp.bottomMargin = dp(20);
        root.addView(score, sp);

        TextView summary = text("Correct answers: " + correct + "\nIncorrect answers: " + incorrect, 19, WHITE, false);
        summary.setGravity(Gravity.CENTER);
        root.addView(summary, matchWrap());

        TextView chartTitle = text("Answer statistics", 18, WHITE, true);
        LinearLayout.LayoutParams ctp = matchWrap();
        ctp.topMargin = dp(34);
        root.addView(chartTitle, ctp);
        addBar("Correct", correct, questions.size(), 0xFF3FA77A);
        addBar("Incorrect", incorrect, questions.size(), 0xFFE05B5B);

        Button again = button("NEW QUIZ");
        LinearLayout.LayoutParams ap = buttonParams();
        ap.topMargin = dp(38);
        root.addView(again, ap);
        again.setOnClickListener(v -> startQuiz());

        Button exit = button("EXIT");
        LinearLayout.LayoutParams ep = buttonParams();
        ep.topMargin = dp(12);
        root.addView(exit, ep);
        exit.setOnClickListener(v -> finish());
    }

    private void addBar(String label, int value, int total, int color) {
        TextView labelView = text(label + "  " + value, 15, WHITE, false);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(12);
        root.addView(labelView, lp);

        LinearLayout track = new LinearLayout(this);
        track.setBackground(round(0xFF3A465D, 8));
        track.setClipToOutline(true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(18));
        tp.topMargin = dp(5);
        root.addView(track, tp);

        View fill = new View(this);
        fill.setBackground(round(color, 8));
        int width = (int) (getResources().getDisplayMetrics().widthPixels - dp(44)) * value / Math.max(1, total);
        track.addView(fill, new LinearLayout.LayoutParams(width, -1));
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(17);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setBackground(round(CORAL, 12));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
        p.leftMargin = dp(18);
        p.rightMargin = dp(18);
        return p;
    }

    private void addSpacer(int weight) {
        root.addView(new View(this), new LinearLayout.LayoutParams(1, 0, weight));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
