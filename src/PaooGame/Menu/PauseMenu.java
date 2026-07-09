package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;

/**
 * @class PauseMenu
 * @brief Menu displayed when the game is paused
 *
 * This menu provides access to actions such as Continue, Save, Settings and Exit.
 */
public class PauseMenu implements Menu
{
    private Panel panel;

    private Button continueButton;
    private Button saveButton;
    private Button exitButton;
    private Button settingsButton;

    private ImageComponent backgroundImage;
    private TextComponent titleText;

    private final JFrame parentFrame;
    private SettingsMenu settingsMenu;

    private final Runnable onContinueAction;
    private final Runnable onSaveAction;
    private final Runnable onExitToStartMenuAction;

    private boolean mounted;


    /**
     * @brief Constructs the pause menu.
     * @param parentFrame The main application window in which the menu is displayed.
     * @param onContinueAction The action executed when Continue is pressed.
     * @param onSaveAction The action executed when Save is pressed.
     * @param onExitToStartMenuAction The action executed when Exit is pressed.
     */
    public PauseMenu(JFrame parentFrame,Runnable onContinueAction,Runnable onSaveAction,Runnable onExitToStartMenuAction)
    {
        this.parentFrame=parentFrame;
        this.onContinueAction=onContinueAction;
        this.onSaveAction=onSaveAction;
        this.onExitToStartMenuAction=onExitToStartMenuAction;
        this.mounted=false;
    }

    /**
     * @brief Initializes all components of the pause menu
     *
     * This method creates the panel, title, background and all the buttons,
     * alongside their associated actions.
     */
    public void initComponent()
    {
        int frameWidth=parentFrame.getWidth();
        int frameHeight=parentFrame.getHeight();
        int buttonWidth=250;
        int buttonHeight=55;
        int buttonX=(frameWidth-buttonWidth)/2;
        int titleWidth=200;
        int titleHeight=40;
        int titleX=(frameWidth-titleWidth)/2;
        int startY=(frameHeight-4*buttonHeight-3*20)/2;
        panel=new Panel();
        panel.initComponent();
        panel.setPanelLayout(null);
        panel.setPosition(new Point(0,0));
        panel.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));
        panel.setBounds(0,0,parentFrame.getWidth(),parentFrame.getHeight());
        panel.setOpaque(true);
        panel.setOpaque(false);

        backgroundImage=new ImageComponent("resources/ui/background/start_menu_background.png");
        backgroundImage.initComponent();
        backgroundImage.setPosition(new Point(0,0));
        backgroundImage.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));

        titleText=new TextComponent("Paused");
        titleText.initComponent();
        titleText.setFont(new Font("Arial",Font.BOLD,36));
        titleText.setForeground(Color.WHITE);
        titleText.setPosition(new Point(titleX+40,startY-60));
        titleText.setSize(new Dimension(titleWidth,titleHeight));

        continueButton=new Button("resources/ui/buttons/continue_button.png");
        continueButton.setName("continue_button");
        continueButton.initComponent();
        continueButton.setPosition(new Point(buttonX,startY));
        continueButton.setSize(new Dimension(buttonWidth,buttonHeight));
        continueButton.setFunctionality(e -> {
            hide();
            if(onContinueAction!=null)onContinueAction.run();
        });

        saveButton=new Button("resources/ui/buttons/save_button.png");
        saveButton.setName("save_button");
        saveButton.initComponent();
        saveButton.setPosition(new Point(buttonX,startY+buttonHeight+20));
        saveButton.setSize(new Dimension(buttonWidth,buttonHeight));
        saveButton.setFunctionality(e -> {
            if(onSaveAction!=null)onSaveAction.run();
        });

        exitButton=new Button("resources/ui/buttons/exit_button.png");
        exitButton.setName("exit_button");
        exitButton.initComponent();
        exitButton.setPosition(new Point(buttonX,startY+3*(buttonHeight+20)));
        exitButton.setSize(new Dimension(buttonWidth,buttonHeight));
        exitButton.setFunctionality(e -> {
            hide();
            if(onExitToStartMenuAction!=null)onExitToStartMenuAction.run();
        });

        settingsMenu=new SettingsMenu(parentFrame,this::show);
        settingsMenu.initComponent();

        settingsButton=new Button("resources/ui/buttons/settings_button.png");
        settingsButton.setName("settings_button");
        settingsButton.initComponent();
        settingsButton.setPosition(new Point(buttonX,startY+2*(buttonHeight+20)));
        settingsButton.setSize(new Dimension(buttonWidth,buttonHeight));
        settingsButton.setFunctionality(e -> {
            hide();
            settingsMenu.show();
        });

        panel.addComponent(backgroundImage);
        panel.addComponent(titleText);
        panel.addComponent(continueButton);
        panel.addComponent(saveButton);
        panel.addComponent(settingsButton);
        panel.addComponent(exitButton);
        panel.setComponentZOrder(backgroundImage,panel.getComponentCount()-1);
        panel.setComponentZOrder(titleText,0);
        panel.setVisible(false);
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
            parentFrame.repaint();
        }
    }

    public void hide()
    {
        if(panel!=null)
        {
            panel.setVisible(false);
            parentFrame.repaint();
        }
    }
}
