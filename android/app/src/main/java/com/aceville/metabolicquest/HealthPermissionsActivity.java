package com.aceville.metabolicquest;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Shown when someone taps the privacy link on the Health Connect permission screen. */
public class HealthPermissionsActivity extends Activity {
    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(12, 17, 16));
        scroll.setFitsSystemWindows(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(28), dp(24), dp(28));
        content.setGravity(Gravity.START);

        TextView title = new TextView(this);
        title.setText(R.string.health_rationale_title);
        title.setTextColor(Color.rgb(248, 250, 252));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(title);

        TextView body = new TextView(this);
        body.setText(R.string.health_rationale_body);
        body.setTextColor(Color.rgb(203, 213, 225));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        body.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = dp(16);
        content.addView(body, bodyParams);

        Button close = new Button(this);
        close.setText(R.string.health_connect_close);
        close.setAllCaps(false);
        close.setTextColor(Color.rgb(5, 46, 22));
        close.setBackgroundColor(Color.rgb(34, 197, 94));
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        closeParams.topMargin = dp(24);
        close.setOnClickListener(v -> finish());
        content.addView(close, closeParams);

        scroll.addView(content);
        setContentView(scroll);
    }
}
