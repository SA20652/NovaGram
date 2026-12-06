/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.drawer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import static org.telegram.messenger.AndroidUtilities.dp;

import androidx.annotation.NonNull;

public class DrawerMenuView extends ScrollView {
    private static final int CONTAINER_VERTICAL_PADDING_DP = 10;
    private static final int SECTION_SPACING_DP = 14;
    private static final int SECTION_HORIZONTAL_MARGIN_DP = 14;
    private static final int SECTION_RADIUS_DP = 24;

    private static final int COLOR_KEY_BACKGROUND = Theme.key_windowBackgroundWhite;

    private final LinearLayout container;
    private Runnable onItemClick;

    private final Paint topGradientPaint = new Paint();
    private LinearGradient topGradient;
    private int lastGradientColor;

    public DrawerMenuView(Context context) {
        super(context);
        setVerticalScrollBarEnabled(false);

        container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, dp(CONTAINER_VERTICAL_PADDING_DP), 0, dp(CONTAINER_VERTICAL_PADDING_DP) + AndroidUtilities.navigationBarHeight);
        addView(container, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        updateGradient();
    }

    public void setOnItemClick(Runnable onItemClick) {
        this.onItemClick = onItemClick;
    }

    public void clearMenu() {
        container.removeAllViews();
    }

    public void rebuildMenu(int currentAccount, BaseFragment fragment) {
        clearMenu();
        var menuContext = MainMenuHelper.createMenuContext(currentAccount, fragment);
        boolean hasVisibleItems = false;
        boolean pendingDivider = false;
        LinearLayout section = null;

        for (int i = 0; i < MainMenuLayout.getMainMenuLayout().size(); i++) {
            int id = MainMenuLayout.getMainMenuLayout().get(i);

            if (id == MainMenuItem.DIVIDER.getId()) {
                if (hasVisibleItems) {
                    pendingDivider = true;
                }
                continue;
            }

            var items = MainMenuHelper.resolveDrawerMenuItems(id, menuContext);
            if (items.isEmpty()) {
                continue;
            }

            if (pendingDivider) {
                View spacer = new View(getContext());
                container.addView(spacer, LayoutHelper.createLinear(
                        LayoutHelper.MATCH_PARENT, SECTION_SPACING_DP
                ));
                section = null;
                pendingDivider = false;
            }

            if (section == null) {
                section = new LinearLayout(getContext());
                section.setOrientation(LinearLayout.VERTICAL);
                section.setBackground(createSectionBackground());
                section.setClipToOutline(true);
                container.addView(section, LayoutHelper.createLinear(
                        LayoutHelper.MATCH_PARENT,
                        LayoutHelper.WRAP_CONTENT,
                        Gravity.FILL_HORIZONTAL,
                        SECTION_HORIZONTAL_MARGIN_DP, 0,
                        SECTION_HORIZONTAL_MARGIN_DP, 0
                ));
            }

            for (var info : items) {
                var itemView = new DrawerMenuItemView(getContext());
                itemView.setMenuItem(id, currentAccount, info.iconRes(), info.text());
                itemView.setOnClickListener(v -> {
                    if (onItemClick != null) {
                        onItemClick.run();
                    }
                    if (info.onClick() != null) {
                        info.onClick().run();
                    }
                });
                if (info.onLongClick() != null) {
                    itemView.setOnLongClickListener(v -> {
                        if (onItemClick != null) {
                            onItemClick.run();
                        }
                        info.onLongClick().run();
                        return true;
                    });
                }
                section.addView(itemView);
            }
            hasVisibleItems = true;
        }
    }

    private static android.graphics.drawable.Drawable createSectionBackground() {
        int tint = Theme.multAlpha(
                Theme.getColor(Theme.key_windowBackgroundWhiteBlackText),
                0.055f
        );
        return Theme.createRoundRectDrawable(dp(SECTION_RADIUS_DP), tint);
    }

    public void updateUnreadCounters(int currentAccount) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View section = container.getChildAt(i);
            if (section instanceof LinearLayout) {
                for (int j = 0; j < ((LinearLayout) section).getChildCount(); j++) {
                    View child = ((LinearLayout) section).getChildAt(j);
                    if (child instanceof DrawerMenuItemView itemView) {
                        itemView.updateUnreadCounter(currentAccount);
                    }
                }
            }
        }
    }

    public void updateColors() {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof LinearLayout section) {
                section.setBackground(createSectionBackground());
                for (int j = 0; j < section.getChildCount(); j++) {
                    View item = section.getChildAt(j);
                    if (item instanceof DrawerMenuItemView itemView) {
                        itemView.updateColors();
                    }
                }
            }
        }
        updateGradient();
    }

    private void updateGradient() {
        int color = Theme.getColor(COLOR_KEY_BACKGROUND);
        if (topGradient == null || color != lastGradientColor) {
            lastGradientColor = color;
            topGradient = new LinearGradient(0, 0, 0, dp(16), new int[]{color, 0x00ffffff & color}, null, Shader.TileMode.CLAMP);
            topGradientPaint.setShader(topGradient);
            invalidate();
        }
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        super.dispatchDraw(canvas);
        if (getScrollY() > 0) {
            canvas.save();
            canvas.translate(0, getScrollY());
            canvas.drawRect(0, 0, getWidth(), dp(16), topGradientPaint);
            canvas.restore();
        }
    }

}
