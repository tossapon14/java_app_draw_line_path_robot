package com.gensurv;

import java.awt.Color;
import java.awt.Insets;

import javax.swing.plaf.basic.BasicTabbedPaneUI;

public class OffsetTabbedPaneUI extends BasicTabbedPaneUI {
    private int leadingOffset = 0;
    private int minHeight = 0;
    private int trailingOffset;

    public OffsetTabbedPaneUI() {
        super();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        shadow = new Color(0,0,0,51 );
        darkShadow = new Color(0,0,0,51 );
        highlight = new Color(186, 212, 250);
        lightHighlight =new Color(240,238,232);
        focus = new Color(0, 0, 0, 0);
        if (contentBorderInsets != null) {
            contentBorderInsets = new Insets(contentBorderInsets.top, -1, -1, -1);
        }
    }


    @Override
    protected int calculateTabHeight(int tabPlacement, int tabIndex,
            int fontHeight) {
        return Math.max(super.calculateTabHeight(tabPlacement, tabIndex, fontHeight), this.minHeight);
    }

    /*
     * (non-Javadoc)
     * 
     * @see javax.swing.plaf.basic.BasicTabbedPaneUI#getTabAreaInsets(int)
     */
    @Override
    protected Insets getTabAreaInsets(int tabPlacement) {
        // ignores tab placement for now
        return new Insets(0, this.leadingOffset, 0, this.trailingOffset);
    }

}