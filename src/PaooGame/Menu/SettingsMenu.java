package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.*;

import PaooGame.Audio.AudioPlayer;
import PaooGame.SaveSystem.SaveManager;
import PaooGame.Settings.GameSettings;
import PaooGame.Game;
import java.util.function.Consumer;

/**
 * @class SettingsMenu
 * @brief Menu used to configure basic game settings.
 *
 * This menu allows the player to adjust options like sound volume, music
 * volume and mute state.
 */
public class SettingsMenu implements Menu
{
    private Panel panel;
    private Panel settingsBox;

    private Button backButton;

    private TextComponent titleText;
    private TextComponent soundLabel;
    private TextComponent musicLabel;
    private TextComponent muteLabel;
    private ImageComponent backgroundImage;

    private JSlider soundSlider;
    private JSlider musicSlider;
    private JCheckBox muteCheckBox;

    private final JFrame parentFrame;
    private final Runnable onBackAction;

    private boolean mounted;
    private TextComponent shadersTitleLabel;
    private TextComponent nebulaFogLabel;
    private TextComponent bloomLabel;
    private TextComponent chromaticAberrationLabel;
    private TextComponent scanlineLabel;
    private TextComponent vignetteLabel;
    private TextComponent distortionLabel;

    private JCheckBox nebulaFogCheckBox;
    private JCheckBox bloomCheckBox;
    private JCheckBox chromaticAberrationCheckBox;
    private JCheckBox scanlineCheckBox;
    private JCheckBox vignetteCheckBox;
    private JCheckBox distortionCheckBox;

    /**
     * @brief Constructs the settings menu
     * @param parentFrame The main application window in which the menu is displayed.
     * @param onBackAction The action executed when the Back button is pressed.
     */
    public SettingsMenu(JFrame parentFrame,Runnable onBackAction)
    {
        this.parentFrame=parentFrame;
        this.onBackAction=onBackAction;
        this.mounted=false;
    }

    /**
     * @brief Initializes all components of the settings menu.
     *
     * This method creates the panel, labels, sliders, checkbox and the Back button.
     */
    public void initComponent()
    {
        int boxWidth=380;
        int boxHeight=400;
        int boxX=(parentFrame.getWidth()-boxWidth)/2;
        int boxY=(parentFrame.getHeight()-boxHeight)/2;
        panel=new Panel();
        panel.setBounds(0,0,parentFrame.getWidth(),parentFrame.getHeight());
        panel.setPanelLayout(null);
        panel.initComponent();
        panel.setOpaque(false);

        backgroundImage=new ImageComponent("resources/ui/background/start_menu_background.png");
        backgroundImage.initComponent();
        backgroundImage.setPosition(new Point(0,0));
        backgroundImage.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));
        settingsBox=new Panel();
        settingsBox.setBounds(boxX,boxY,boxWidth,boxHeight);
        settingsBox.setPanelLayout(null);
        settingsBox.initComponent();
        settingsBox.setBackground(new Color(150,150,150,180));
        settingsBox.setOpaque(true);
        settingsBox.setBorder(new EmptyBorder(10,10,10,10));

        titleText=new TextComponent("Settings");
        titleText.initComponent();
        titleText.setForeground(Color.BLACK);
        titleText.setFont(new Font("Arial",Font.BOLD,24));
        titleText.setPosition(new Point(125,15));
        titleText.setSize(new Dimension(140,30));

        soundLabel=new TextComponent("Sound");
        soundLabel.initComponent();
        soundLabel.setForeground(Color.BLACK);
        soundLabel.setFont(new Font("Arial",Font.BOLD,14));
        soundLabel.setPosition(new Point(30,60));
        soundLabel.setSize(new Dimension(100,20));

        musicLabel=new TextComponent("Music");
        musicLabel.initComponent();
        musicLabel.setForeground(Color.BLACK);
        musicLabel.setFont(new Font("Arial",Font.BOLD,14));
        musicLabel.setPosition(new Point(30,110));
        musicLabel.setSize(new Dimension(100,20));

        muteLabel=new TextComponent("Mute all");
        muteLabel.initComponent();
        muteLabel.setForeground(Color.BLACK);
        muteLabel.setFont(new Font("Arial",Font.BOLD,14));
        muteLabel.setPosition(new Point(30,160));
        muteLabel.setSize(new Dimension(100,20));

        soundSlider=createSlider();
        soundSlider.setBounds(30,80,300,35);
        soundSlider = createSlider();
        soundSlider.setBounds(30, 80, 300, 35);
        soundSlider.setValue((int)(AudioPlayer.getGlobalVolume() * 100));
        soundSlider.addChangeListener(e -> {
            if (!muteCheckBox.isSelected())
                AudioPlayer.setGlobalVolume(soundSlider.getValue() / 100.0f);

            SaveManager.getInstance().store("Settings", "soundVolume", soundSlider.getValue() / 100.0f);
        });

        musicSlider=createSlider();
        musicSlider.setBounds(30,130,300,35);
        musicSlider.setValue(70);

        muteCheckBox = new JCheckBox();
        muteCheckBox.setBounds(110, 158, 20, 20);
        muteCheckBox.setOpaque(false);
        muteCheckBox.setSelected(AudioPlayer.isMuted());
        muteCheckBox.addActionListener(e -> {
            boolean muted = muteCheckBox.isSelected();

            soundSlider.setEnabled(!muted);
            musicSlider.setEnabled(!muted);

            if (muted) AudioPlayer.mute();
            else AudioPlayer.unmute();

            SaveManager.getInstance().store("Settings", "muted", muted);
        });

        shadersTitleLabel=new TextComponent("Shaders");
        shadersTitleLabel.initComponent();
        shadersTitleLabel.setForeground(Color.BLACK);
        shadersTitleLabel.setFont(new Font("Arial",Font.BOLD,16));
        shadersTitleLabel.setPosition(new Point(30,205));
        shadersTitleLabel.setSize(new Dimension(130,22));

        Game game=Game.getInstance();

        nebulaFogLabel = createShaderLabel("Nebula fog", 30, 235);
        nebulaFogCheckBox = createShaderCheckBox(
                120,
                233,
                game.isNebulaFogShaderEnabled(),
                value -> {
                    game.setNebulaFogShaderEnabled(value);
                    SaveManager.getInstance().store("Settings", "nebulaFog", value);
                }
        );

        bloomLabel = createShaderLabel("Bloom", 30, 265);
        bloomCheckBox = createShaderCheckBox(
                120,
                263,
                game.isBloomShaderEnabled(),
                value -> {
                    game.setBloomShaderEnabled(value);
                    SaveManager.getInstance().store("Settings", "bloom", value);
                }
        );

        chromaticAberrationLabel = createShaderLabel("Chromatic", 30, 295);
        chromaticAberrationCheckBox = createShaderCheckBox(
                120,
                293,
                game.isChromaticAberrationEnabled(),
                value -> {
                    game.setChromaticAberrationEnabled(value);
                    SaveManager.getInstance().store("Settings", "chromaticAberration", value);
                }
        );

        scanlineLabel = createShaderLabel("Scanline", 200, 235);
        scanlineCheckBox = createShaderCheckBox(
                300,
                233,
                game.isScanlineShaderEnabled(),
                value -> {
                    game.setScanlineShaderEnabled(value);
                    SaveManager.getInstance().store("Settings", "scanline", value);
                }
        );

        vignetteLabel = createShaderLabel("Vignette", 200, 265);
        vignetteCheckBox = createShaderCheckBox(
                300,
                263,
                game.isVignetteShaderEnabled(),
                value -> {
                    game.setVignetteShaderEnabled(value);
                    SaveManager.getInstance().store("Settings", "vignette", value);
                }
        );

        distortionLabel = createShaderLabel("Distortion", 200, 295);
        distortionCheckBox = createShaderCheckBox(
                300,
                293,
                game.isDistortionShaderEnabled(),
                value -> {
                    game.setDistortionShaderEnabled(value);
                    SaveManager.getInstance().store("Settings", "distortion", value);
                }
        );

        backButton=new Button("resources/ui/buttons/back_button.png");
        backButton.setName("back_button");
        backButton.initComponent();
        backButton.setPosition(new Point(135,340));
        backButton.setSize(new Dimension(110,35));
        backButton.setFunctionality(e -> {
            hide();
            if(onBackAction!=null)onBackAction.run();
        });

        settingsBox.addComponent(titleText);
        settingsBox.addComponent(soundLabel);
        settingsBox.addComponent(musicLabel);
        settingsBox.addComponent(muteLabel);
        settingsBox.add(soundSlider);
        settingsBox.add(musicSlider);
        settingsBox.add(muteCheckBox);
        settingsBox.addComponent(backButton);

        panel.addComponent(backgroundImage);
        panel.addComponent(settingsBox);
        settingsBox.addComponent(shadersTitleLabel);
        settingsBox.addComponent(nebulaFogLabel);
        settingsBox.addComponent(bloomLabel);
        settingsBox.addComponent(chromaticAberrationLabel);
        settingsBox.addComponent(scanlineLabel);
        settingsBox.addComponent(vignetteLabel);
        settingsBox.addComponent(distortionLabel);

        settingsBox.add(nebulaFogCheckBox);
        settingsBox.add(bloomCheckBox);
        settingsBox.add(chromaticAberrationCheckBox);
        settingsBox.add(scanlineCheckBox);
        settingsBox.add(vignetteCheckBox);
        settingsBox.add(distortionCheckBox);
        panel.setComponentZOrder(backgroundImage,panel.getComponentCount()-1);
        panel.setComponentZOrder(settingsBox,0);
        panel.setVisible(false);
    }

    /**
     * @brief Creates and configures a default volume slider.
     * @return A configured JSlider instance.
     */
    private JSlider createSlider()
    {
        JSlider slider=new JSlider(0,100,50);
        slider.setOpaque(false);
        slider.setPaintTicks(false);
        slider.setPaintLabels(false);
        slider.setFocusable(false);
        return slider;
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
        syncShaderCheckBoxes();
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
        renderComponents();
        //if(panel!=null)
        //{
         //   panel.setVisible(true);
         //   panel.renderComponents();
        //}
    }

    public void hide()
    {
        if(panel!=null)
        {
            panel.setVisible(false);
            parentFrame.revalidate();
            parentFrame.repaint();
        }
    }

    public int getSoundVolume()
    {
        return soundSlider.getValue();
    }

    public int getMusicVolume()
    {
        return musicSlider.getValue();
    }

    public boolean isMuted()
    {
        return muteCheckBox.isSelected();
    }

    private TextComponent createShaderLabel(String text,int x,int y)
    {
        TextComponent label=new TextComponent(text);
        label.initComponent();
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Arial",Font.BOLD,13));
        label.setPosition(new Point(x,y));
        label.setSize(new Dimension(100,20));
        return label;
    }

    private JCheckBox createShaderCheckBox(
            int x,
            int y,
            boolean selected,
            Consumer<Boolean> onToggle
    )
    {
        JCheckBox checkBox = new JCheckBox();
        checkBox.setBounds(x, y, 20, 20);
        checkBox.setOpaque(false);
        checkBox.setSelected(selected);

        checkBox.addActionListener(e -> {
            boolean value = checkBox.isSelected();
            onToggle.accept(value);
        });

        return checkBox;
    }

    private void syncShaderCheckBoxes()
    {
        Game game=Game.getInstance();
        nebulaFogCheckBox.setSelected(game.isNebulaFogShaderEnabled());
        bloomCheckBox.setSelected(game.isBloomShaderEnabled());
        chromaticAberrationCheckBox.setSelected(game.isChromaticAberrationEnabled());
        scanlineCheckBox.setSelected(game.isScanlineShaderEnabled());
        vignetteCheckBox.setSelected(game.isVignetteShaderEnabled());
        distortionCheckBox.setSelected(game.isDistortionShaderEnabled());
    }
}
