package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;

/**
 * @class StartMenu
 * @brief The Main menu displayed when the game starts.
 *
 * This menu provides access to the main actions available before gameplay,
 * such as Play, Settings and Exit, and also may expose secondary options
 * like New Game or Load Game.
 */
public class StartMenu implements Menu
{
    private final Runnable onLoadGameAction;
    private Panel panel;

    private Button settingsButton;
    private Button playButton;
    private Button exitButton;
    private Button newGameButton;
    private Button loadGameButton;
    private Button backButton;

    private ImageComponent backgroundImage;
    private ImageComponent titleImage;

    private final JFrame parentFrame;
    private boolean mounted;

    private SettingsMenu settingsMenu;
    private final Runnable onNewGameAction;

    /**
     * @brief Constructs the start menu
     * @param parentFrame The main window in which the menu is displayed.
     */
    public StartMenu(JFrame parentFrame,
                     Runnable onNewGameAction,
                     Runnable onLoadGameAction)
    {
        this.parentFrame=parentFrame;
        this.mounted=false;
        this.onNewGameAction=onNewGameAction;
        this.onLoadGameAction=onLoadGameAction;
    }

    /**
     * @brief It is initializing all the visual components of the start menu.
     *
     * This method creates the panel, buttons, background images and other actions
     * associated with the main menu.
     */
    public void initComponent()
    {
        panel=new Panel();
        panel.setBounds(0,0,parentFrame.getWidth(),parentFrame.getHeight());
        panel.setPanelLayout(null);
        panel.initComponent();

        int buttonWidth=360;
        int buttonHeight=80;
        int spacing=25;
        int centerX=(parentFrame.getWidth()-buttonWidth)/2;
        int firstButtonY=300;
        int titleWidth=700;
        int titleHeight=300;
        int titleX=(parentFrame.getWidth()-titleWidth)/2;

        settingsMenu=new SettingsMenu(parentFrame,this::show);
        settingsMenu.initComponent();

        backgroundImage=new ImageComponent("resources/ui/background/start_menu_background.png");
        backgroundImage.initComponent();
        backgroundImage.setPosition(new Point(0,0));
        backgroundImage.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));

        titleImage=new ImageComponent("resources/ui/logo/game_logo.png");
        titleImage.initComponent();
        titleImage.setPosition(new Point(titleX,60));
        titleImage.setSize(new Dimension(titleWidth,titleHeight));

        playButton=new Button("resources/ui/buttons/play_button.png");
        playButton.setName("play_button");
        playButton.initComponent();
        playButton.setPosition(new Point(centerX,firstButtonY));
        playButton.setSize(new Dimension(buttonWidth,buttonHeight));

        settingsButton=new Button("resources/ui/buttons/settings_button.png");
        settingsButton.setName("settings_button");
        settingsButton.initComponent();
        settingsButton.setPosition(new Point(centerX,firstButtonY+buttonHeight+spacing));
        settingsButton.setSize(new Dimension(buttonWidth,buttonHeight));

        exitButton=new Button("resources/ui/buttons/exit_button.png");
        exitButton.setName("exit_button");
        exitButton.initComponent();
        exitButton.setPosition(new Point(centerX,firstButtonY+2*buttonHeight+2*spacing));
        exitButton.setSize(new Dimension(buttonWidth,buttonHeight));
        exitButton.setFunctionality(e -> System.exit(0));

        newGameButton=new Button("resources/ui/buttons/new_game_button.png");
        newGameButton.setName("new_game_button");
        newGameButton.initComponent();
        newGameButton.setPosition(new Point(centerX,firstButtonY));
        newGameButton.setSize(new Dimension(buttonWidth,buttonHeight));
        newGameButton.setVisibility(false);

        loadGameButton=new Button("resources/ui/buttons/load_game_button.png");
        loadGameButton.setName("load_game_button");
        loadGameButton.initComponent();
        loadGameButton.setPosition(new Point(centerX,firstButtonY+buttonHeight+spacing));
        loadGameButton.setSize(new Dimension(buttonWidth,buttonHeight));
        loadGameButton.setVisibility(false);

        backButton=new Button("resources/ui/buttons/back_button.png");
        backButton.setName("back_button");
        backButton.initComponent();
        backButton.setPosition(new Point(centerX,firstButtonY+2*buttonHeight+2*spacing));
        backButton.setSize(new Dimension(buttonWidth,buttonHeight));
        backButton.setVisibility(false);

        playButton.setFunctionality(e -> showPlayButtons());
        backButton.setFunctionality(e -> showMainButtons());
        newGameButton.setFunctionality(e ->
        {
            hide();
            if(onNewGameAction!=null)onNewGameAction.run();
        });
        loadGameButton.setFunctionality(e ->
        {
            hide();

            if(onLoadGameAction != null)
                onLoadGameAction.run();
        });
        settingsButton.setFunctionality(e -> {hide();settingsMenu.show();});

        panel.addComponent(backgroundImage);
        panel.addComponent(titleImage);
        panel.addComponent(playButton);
        panel.addComponent(settingsButton);
        panel.addComponent(exitButton);
        panel.addComponent(newGameButton);
        panel.addComponent(loadGameButton);
        panel.addComponent(backButton);

        panel.setComponentZOrder(backgroundImage,panel.getComponentCount()-1);
        panel.setComponentZOrder(titleImage,0);
    }

    /**
     * @brief Displays the secondary play-related options
     *
     * This hides the main buttons and shows actions like New Game,
     * Load Game and Back.
     */
    private void showPlayButtons()
    {
        playButton.setVisibility(false);
        settingsButton.setVisibility(false);
        exitButton.setVisibility(false);
        newGameButton.setVisibility(true);
        loadGameButton.setVisibility(true);
        backButton.setVisibility(true);
        panel.renderComponents();
    }

    /**
     * @brief Restores the main start menu buttons
     *
     * This method hides the play submenu and displays the main actions again
     */
    private void showMainButtons()
    {
        playButton.setVisibility(true);
        settingsButton.setVisibility(true);
        exitButton.setVisibility(true);
        newGameButton.setVisibility(false);
        loadGameButton.setVisibility(false);
        backButton.setVisibility(false);
        panel.renderComponents();
    }

    @Override
    public boolean renderComponents()
    {
        if(panel==null)return false;
        if(!mounted)
        {
            parentFrame.add(panel);
            parentFrame.setComponentZOrder(panel,0);
            mounted=true;
        }
        panel.setVisible(true);
        panel.renderComponents();
        parentFrame.revalidate();
        parentFrame.repaint();
        return true;
    }

    @Override
    public boolean addComponent(UIComponent component)
    {
        if(panel==null)return false;
        return panel.addComponent(component);
    }

    @Override
    public boolean deleteComponentAtIndex(int index)
    {
        if(panel==null)return false;
        return panel.deleteComponentAtIndex(index);
    }

    @Override
    public boolean setActiveByTag(String tag, boolean active)
    {
        if(panel==null)return false;
        return panel.setActiveByTag(tag,active);
    }

    public void show()
    {
        if(panel!=null)
        {
            panel.setVisible(true);
            panel.renderComponents();
        }
    }

    public void hide()
    {
        if(panel!=null)panel.setVisible(false);
    }
}
