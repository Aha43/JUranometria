package juranometria.ui;

import juranometria.chart.SkyPosition;

/**
 * What holds the page while a reader's hand would move it (issue #770,
 * rulings M-6, M-7 and M-11 on #764).
 *
 * <p>The pointer's two interactions ask this before they move anything:
 * the drag, and the wheel. Nothing holds the page until something says
 * so, which is the atlas as it was.
 */
public interface ViewHold {

    /** Nothing held: every drag and every wheel step is the reader's. */
    ViewHold NONE = new ViewHold() {
        @Override
        public boolean alongTheLine() {
            return false;
        }

        @Override
        public boolean held() {
            return false;
        }

        @Override
        public void dragTo(SkyPosition centre) {
            throw new IllegalStateException("nothing holds the page to a line");
        }
    };

    /**
     * Whether the page is kept on a line: a drag is then read on the
     * page's centre column and handed to {@link #dragTo}, and a wheel
     * step keeps the page centre instead of the sky under the pointer.
     */
    boolean alongTheLine();

    /** Whether no drag pans and no step zooms at all. */
    boolean held();

    /**
     * The centre a drag read on the centre column asks for; the holder
     * puts the page on its line there, or leaves it where it is.
     */
    void dragTo(SkyPosition centre);
}
