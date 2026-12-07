package interface_adapter.browse;

import interface_adapter.ViewModel;

/** The view model for the Browse screen. */
public class BrowseViewModel
        extends ViewModel<BrowseState> {

    public static final String VIEW_NAME = "browse";

    /** Creates the view model with an empty state. */
    public BrowseViewModel() {
        super(VIEW_NAME);
        setState(new BrowseState());
    }
}
