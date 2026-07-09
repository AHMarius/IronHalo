package PaooGame.Scene;

import PaooGame.Menu.ImageComponent;
import PaooGame.Menu.Menu;
import PaooGame.Menu.Panel;
import PaooGame.Menu.UIComponent;
import PaooGame.Progress.GameProgress;
import javax.swing.*;
import java.awt.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.util.function.IntConsumer;

/**
 * @class LevelTransitionMenu
 * @brief Menu displayed when the player reaches a level transition edge.
 *
 * This menu appears over the game scene and allows the player to either
 * go back into the current level or move to the next available scene.
 */
public class LevelTransitionMenu implements Menu
{
    private static final String BACKGROUND_PATH="resources/ui/background/start_menu_background.png";
    private final JFrame        parentFrame;
    private final LevelRegistry levelRegistry;
    private final GameProgress  gameProgress;
    private final Runnable      onGoBack;
    private final IntConsumer   onSceneSelected;
    private Panel               panel;
    private boolean             mounted;
    private static class StoryEntry
    {
        private final String title;
        private final String body;
        private StoryEntry(String title,String body)
        {
            this.title=title;
            this.body=body;
        }
    }

    /**
     * @brief Constructs a level transition menu.
     * @param parentFrame The frame on which the menu will be displayed.
     * @param levelRegistry Registry containing scene identifiers and unlock state.
     * @param onGoBack Action executed when the player chooses to return to the current level.
     * @param onSceneSelected Action executed when the player chooses a target scene.
     */
    public LevelTransitionMenu(JFrame parentFrame,LevelRegistry levelRegistry,GameProgress gameProgress,Runnable onGoBack,IntConsumer onSceneSelected)
    {
        this.parentFrame=parentFrame;
        this.levelRegistry=levelRegistry;
        this.gameProgress=gameProgress;
        this.onGoBack=onGoBack;
        this.onSceneSelected=onSceneSelected;
        this.mounted=false;
    }

    public LevelTransitionMenu(JFrame parentFrame,LevelRegistry levelRegistry,Runnable onGoBack,IntConsumer onSceneSelected)
    {
        this(parentFrame,levelRegistry,new GameProgress(),onGoBack,onSceneSelected);
    }

    /**
     * @brief Initializes the root panel used by the transition menu.
     */
    public void initComponent()
    {
        panel=new Panel();
        panel.initComponent();
        panel.setPanelLayout(null);
        panel.setPosition(new Point(0,0));
        panel.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));
        panel.setBounds(0,0,parentFrame.getWidth(),parentFrame.getHeight());
        panel.setOpaque(false);
        panel.setVisible(false);
    }


    /**
     * @brief Builds and displays the menu for the current transition edge.
     * @param currentSceneId The identifier of the scene where the player currently is.
     * @param side The side of the scene reached by the player.
     */
    public void showForEdge(int currentSceneId,TransitionSide side)
    {
        if(panel==null)
            return;
        panel.removeAll();
        addBackground();
        Integer target=getTargetScene(currentSceneId,side);
        String message=getTransitionMessage(currentSceneId,side,target);
        StoryEntry story=getTransitionStory(currentSceneId,side,target);
        int optionCount=target==null ? 1 : 2;
        JPanel optionPanel=createCenterPanel(optionCount,message,story);
        addTitle(optionPanel,message);
        Font titleFont=new Font("Arial",Font.BOLD,21);
        int titleHeight=calculateTextBlockHeight(message,optionPanel.getWidth()-80,titleFont);
        int buttonWidth=Math.min(320,optionPanel.getWidth()-90);
        int buttonHeight=56;
        int buttonX=(optionPanel.getWidth()-buttonWidth)/2;
        int buttonY=32+titleHeight+28;
        if(story!=null)
        {
            int storyX=40;
            int storyWidth=optionPanel.getWidth()-80;
            int storyY=32+titleHeight+18;
            addStoryBox(optionPanel,story,storyX,storyY,storyWidth);
            buttonY=storyY+calculateStoryBoxHeight(story,storyWidth)+26;
        }
        int spacing=18;
        addActionButton(optionPanel,"Go Back",buttonX,buttonY,buttonWidth,buttonHeight, () ->
        {
            if(onGoBack!=null)
                onGoBack.run();
        });

        if(target!=null)
        {
            buttonY+=buttonHeight+spacing;
            addActionButton(optionPanel,getButtonText(target,side),buttonX,buttonY,buttonWidth,buttonHeight,() ->
            {
                levelRegistry.unlock(target);
                if(onSceneSelected!=null)
                    onSceneSelected.accept(target);
            });
        }
        panel.add(optionPanel);
        panel.setComponentZOrder(optionPanel,0);
        renderComponents();
    }

    /**
     * @brief Adds the background image component to the transition menu panel.
     */
    private void addBackground()
    {
        ImageComponent background=new ImageComponent(BACKGROUND_PATH);
        background.initComponent();
        background.setPosition(new Point(0,0));
        background.setSize(new Dimension(parentFrame.getWidth(),parentFrame.getHeight()));
        panel.add(background);
        panel.setComponentZOrder(background,panel.getComponentCount()-1);
    }

    /**
     * @brief Creates the centered transparent panel that holds the title and buttons.
     * @param optionCount Number of action buttons that will be displayed.
     * @return A configured JPanel placed in the center of the frame.
     */
    private JPanel createCenterPanel(int optionCount,String message,StoryEntry story)
    {
        Font titleFont=new Font("Arial",Font.BOLD,21);
        FontMetrics titleMetrics=parentFrame.getFontMetrics(titleFont);
        int maxPanelWidth=Math.min(780,parentFrame.getWidth()-160);
        int minPanelWidth=560;
        int topPadding=32;
        int buttonWidth=320;
        int horizontalPadding=80;
        int messageWidth=titleMetrics.stringWidth(message==null ? "": message);
        int desiredPanelWidth=Math.max(buttonWidth+120,messageWidth+horizontalPadding);
        if(story!=null)
            desiredPanelWidth=Math.max(desiredPanelWidth,660);
        int panelWidth=Math.max(minPanelWidth,desiredPanelWidth);
        panelWidth=Math.min(panelWidth,maxPanelWidth);
        int titleWidth=panelWidth-80;
        int titleHeight=calculateTextBlockHeight(message,titleWidth,titleFont);
        int storyGap=story==null ? 0 : 18;
        int storyHeight=story==null ? 0 : calculateStoryBoxHeight(story,panelWidth-80);
        int titleButtonGap=story==null ? 28 : 26;
        int buttonHeight=56;
        int buttonSpacing=18;
        int bottomPadding=32;
        int panelHeight=topPadding+titleHeight+storyGap+storyHeight+titleButtonGap+
                optionCount*buttonHeight+(optionCount-1)*buttonSpacing+bottomPadding;
        int x=(parentFrame.getWidth()-panelWidth)/2;
        int y=(parentFrame.getHeight()-panelHeight)/2;
        JPanel optionPanel=new JPanel(null)
        {
            @Override
            protected void paintComponent(Graphics g)
            {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,180));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,30,30);
                g2.setColor(new Color(255,255,255,90));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,30,30);
                g2.dispose();
            }
        };
        optionPanel.setBounds(x,y,panelWidth,panelHeight);
        optionPanel.setOpaque(false);
        return optionPanel;
    }

    /**
     * @brief Adds the menu title to the option panel.
     * @param optionPanel The panel that receives the title label.
     */
    private void addTitle(JPanel optionPanel, String message)
    {
        JTextPane title = new JTextPane();

        title.setText(message == null ? "" : message);
        title.setEditable(false);
        title.setFocusable(false);
        title.setOpaque(false);

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setHighlighter(null);

        StyledDocument doc = title.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);

        int titleX = 40;
        int titleY = 32;
        int titleWidth = optionPanel.getWidth() - 80;
        int titleHeight = calculateTextBlockHeight(message, titleWidth, title.getFont());

        title.setBounds(titleX, titleY, titleWidth, titleHeight);

        optionPanel.add(title);
    }

    /**
     * @brief Adds the story/lore box used before entering a level or boss scene.
     */
    private void addStoryBox(JPanel optionPanel,StoryEntry story,int x,int y,int width)
    {
        int height=calculateStoryBoxHeight(story,width);
        JPanel storyBox=new JPanel(null)
        {
            @Override
            protected void paintComponent(Graphics g)
            {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(8,14,26,205));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,22,22);
                g2.setColor(new Color(90,190,255,120));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,22,22);
                g2.setColor(new Color(90,190,255,110));
                g2.drawLine(18,42,getWidth()-18,42);
                g2.dispose();
            }
        };
        storyBox.setOpaque(false);
        storyBox.setBounds(x,y,width,height);
        Font titleFont=new Font("Arial",Font.BOLD,16);
        Font bodyFont=new Font("Arial",Font.PLAIN,15);
        JTextPane title=createStoryTextPane(story.title,titleFont,new Color(150,220,255));
        title.setBounds(18,12,width-36,24);
        int bodyY=52;
        int bodyHeight=calculateTextBlockHeight(story.body,width-36,bodyFont);
        JTextPane body=createStoryTextPane(story.body,bodyFont,new Color(230,235,245));
        body.setBounds(18,bodyY,width-36,bodyHeight);
        storyBox.add(title);
        storyBox.add(body);
        optionPanel.add(storyBox);
    }

    private JTextPane createStoryTextPane(String text,Font font,Color color)
    {
        JTextPane pane=new JTextPane();
        pane.setText(text==null ? "": text);
        pane.setEditable(false);
        pane.setFocusable(false);
        pane.setOpaque(false);
        pane.setForeground(color);
        pane.setFont(font);
        pane.setHighlighter(null);
        StyledDocument doc=pane.getStyledDocument();
        SimpleAttributeSet left=new SimpleAttributeSet();
        StyleConstants.setAlignment(left,StyleConstants.ALIGN_LEFT);
        doc.setParagraphAttributes(0,doc.getLength(),left,false);
        return pane;
    }

    private int calculateStoryBoxHeight(StoryEntry story,int width)
    {
        if(story==null)
            return 0;
        Font bodyFont=new Font("Arial",Font.PLAIN,15);
        int bodyHeight=calculateTextBlockHeight(story.body,width-36,bodyFont);
        return 52+bodyHeight+18;
    }

    private int calculateTextBlockHeight(String text, int maxWidth, Font font)
    {
        FontMetrics metrics = parentFrame.getFontMetrics(font);
        int lineCount = calculateWrappedLineCount(text, maxWidth, metrics);
        int lineHeight = metrics.getHeight();
        return Math.max(32, lineCount * lineHeight + 6);
    }

    private int calculateWrappedLineCount(String text, int maxWidth, FontMetrics metrics)
    {
        if(text == null || text.trim().isEmpty())
            return 1;
        String[] words = text.trim().split("\\s+");

        int lineCount = 1;
        StringBuilder currentLine = new StringBuilder();

        for(String word : words)
        {
            String candidate;

            if(currentLine.length() == 0)
                candidate = word;
            else
                candidate = currentLine + " " + word;

            if(metrics.stringWidth(candidate) <= maxWidth)
            {
                currentLine = new StringBuilder(candidate);
            }
            else
            {
                lineCount++;
                currentLine = new StringBuilder(word);
            }
        }

        return lineCount;
    }

    /**
     * @brief Adds a styled action button to a parent panel.
     * @param parent The panel that receives the button.
     * @param text Text displayed on the button.
     * @param x Button x coordinate.
     * @param y Button y coordinate.
     * @param width Button width.
     * @param height Button height.
     * @param action Action executed when the button is pressed.
     */
    private void addActionButton(JPanel parent,String text,int x,int y,int width,int height,Runnable action)
    {
        JButton button=new JButton(text);
        button.setBounds(x,y,width,height);
        button.setFont(new Font("Arial",Font.BOLD,21));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(25,25,35,230));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(new Color(255,255,255,180),2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e ->
        {
            if(action!=null)
                action.run();
        });
        parent.add(button);
    }

    /**
     * @brief Determines the scene that can be reached from the current edge.
     * @param currentSceneId The identifier of the current scene.
     * @param side The side of the scene reached by the player.
     * @return The target scene id, or null if no transition exists.
     */
    private Integer getTargetScene(int currentSceneId,TransitionSide side)
    {
        if(side==TransitionSide.LEFT)
        {
            switch(currentSceneId)
            {
                case LevelRegistry.LEVEL_1:
                case LevelRegistry.LEVEL_2:
                case LevelRegistry.LEVEL_3:
                    return LevelRegistry.SHOP;
                case LevelRegistry.BOSS_1:
                case LevelRegistry.BOSS_2:
                case LevelRegistry.BOSS_3:
                    return gameProgress.getLevelSceneForBoss(currentSceneId);
                default:
                    return null;
            }
        }

        switch(currentSceneId)
        {
            case LevelRegistry.SHOP:
                int nextLevel=gameProgress.getNextLevelFromShop();
                return nextLevel==-1 ? null : nextLevel;
            case LevelRegistry.LEVEL_1:
            case LevelRegistry.LEVEL_2:
            case LevelRegistry.LEVEL_3:
                return gameProgress.canEnterBossFromLevel(currentSceneId) ? gameProgress.getBossSceneForLevel(currentSceneId) : null;
            case LevelRegistry.BOSS_1:
            case LevelRegistry.BOSS_2:
            case LevelRegistry.BOSS_3:
                return gameProgress.isBossDefeated(currentSceneId) ? LevelRegistry.SHOP : null;
            default:
                return null;
        }
    }

    /**
     * @brief Builds the text displayed on the transition button.
     * @param targetSceneId The scene id that will be loaded.
     * @param side The transition side used by the player.
     * @return A readable button label for the target scene.
     */
    private String getButtonText(int targetSceneId,TransitionSide side)
    {
        if(targetSceneId==LevelRegistry.SHOP)
            return "Go to Shop";
        if(GameProgress.isBossScene(targetSceneId))
            return "Go to Boss";
        if(side==TransitionSide.LEFT)
            return "Go to Previous Level";
        return "Go to Next Level";
    }

    /**
     * @brief Mounts and displays the transition menu components.
     * @return True if the menu was rendered successfully.
     */
    @Override
    public boolean renderComponents()
    {
        if(panel==null)
            return false;
        if(!mounted)
        {
            parentFrame.add(panel);
            parentFrame.setComponentZOrder(panel,0);
            mounted=true;
        }
        panel.setVisible(true);
        panel.revalidate();
        panel.repaint();
        parentFrame.revalidate();
        parentFrame.repaint();
        return true;
    }

    public void hide()
    {
        if(panel!=null)
            panel.setVisible(false);
    }

    public boolean isVisible()
    {
        return panel!=null&&panel.isVisible();
    }


    /**
     * @brief Adds a UI component to the transition menu panel.
     * @param component Component that will be added.
     * @return True if the component was added successfully, false otherwise.
     */
    @Override
    public boolean addComponent(UIComponent component)
    {
        return panel!=null&&panel.addComponent(component);
    }

    /**
     * @brief Removes a component from the transition menu by index.
     * @param index Index of the component that should be removed.
     * @return True if the component was removed successfully, false otherwise.
     */
    @Override
    public boolean deleteComponentAtIndex(int index)
    {
        return panel!=null&&panel.deleteComponentAtIndex(index);
    }

    /**
     * @brief Changes the active state of components matching a tag.
     * @param tag Tag used to identify the target components.
     * @param active New active state.
     * @return True if at least one matching component was updated, false otherwise.
     */
    @Override
    public boolean setActiveByTag(String tag,boolean active)
    {
        return panel!=null&&panel.setActiveByTag(tag,active);
    }

    private String getTransitionMessage(int currentSceneId,TransitionSide side,Integer target)
    {
        if(target!=null)
        {
            if(GameProgress.isBossScene(currentSceneId)&&target==LevelRegistry.SHOP&&side==TransitionSide.RIGHT)
            {
                if(currentSceneId==LevelRegistry.BOSS_3)
                    return "Final transmission received";
                return "Boss defeated: route secured";
            }
            if(currentSceneId==LevelRegistry.SHOP&&GameProgress.isLevelScene(target))
                return "Next deployment: "+getSceneDisplayName(target);
            if(GameProgress.isLevelScene(currentSceneId)&&GameProgress.isBossScene(target))
                return "Guardian signal detected: "+gameProgress.getBossNameForScene(target);
            return "Choose your route";
        }

        if(side==TransitionSide.RIGHT&&GameProgress.isLevelScene(currentSceneId))
        {
            int required=gameProgress.getRequiredCreditsForLevel(currentSceneId);
            int earned=gameProgress.getCreditsEarnedInCurrentLevel();
            String bossName=gameProgress.getBossNameForLevel(currentSceneId);
            return "Locked: earn "+required+" credits to unlock "+bossName+" ("+earned+"/"+required+")";
        }

        if(side==TransitionSide.RIGHT&&GameProgress.isBossScene(currentSceneId))
            return "Locked: defeat " + gameProgress.getBossNameForScene(currentSceneId) + " first";
        if(currentSceneId==LevelRegistry.SHOP&&gameProgress.getNextLevelFromShop()==-1)
            return "Campaign completed";
        return "No route available here";
    }

    /**
     * @brief Selects the story shown in transition menus.
     *
     * Stories are displayed only for the two important forward transitions:
     * Shop -> Level and Level -> Boss. Backtracking keeps the old compact menu.
     */
    private StoryEntry getTransitionStory(int currentSceneId,TransitionSide side,Integer target)
    {
        if(target==null)
            return null;
        if(currentSceneId==LevelRegistry.SHOP&&GameProgress.isLevelScene(target))
            return getLevelStory(target);
        if(side==TransitionSide.RIGHT&&GameProgress.isLevelScene(currentSceneId)&&GameProgress.isBossScene(target))
            return getBossStory(target);
        if(side==TransitionSide.RIGHT&&GameProgress.isBossScene(currentSceneId)&&target==LevelRegistry.SHOP&&gameProgress.isBossDefeated(currentSceneId))
            return getBossVictoryStory(currentSceneId);
        return null;
    }

    private StoryEntry getLevelStory(int levelSceneId)
    {
        switch(levelSceneId)
        {
            case LevelRegistry.LEVEL_1:
                return new StoryEntry(
                        "Mission Briefing // Halo Ring",
                        "The outer ring is still unstable, but enemy patrols are light. Use this sector to gather credits, test the ship upgrades and break through the Scout screen guarding the first orbital route."
                );
            case LevelRegistry.LEVEL_2:
                return new StoryEntry(
                        "Mission Briefing // Fracture Ring",
                        "The signal grows harsher inside the fractured belt. Fighter-class ships are now more frequent, their armor is stronger, and every asteroid field can turn into a crossfire zone."
                );
            case LevelRegistry.LEVEL_3:
                return new StoryEntry(
                        "Mission Briefing // Void Ring",
                        "The Void Ring is the last defense line before the planet. Torpedo ships dominate this sector, the enemy fleet is at full strength, and every mistake costs fuel, armor and time."
                );
            default:
                return null;
        }
    }

    private StoryEntry getBossStory(int bossSceneId)
    {
        switch(bossSceneId)
        {
            case LevelRegistry.BOSS_1:
                return new StoryEntry(
                        "Threat Report // Halo Cruiser",
                        "The Halo Cruiser protects the passage to the deeper rings. It fights from range and calls Scout reinforcements, so clear its escorts quickly before the arena becomes crowded."
                );
            case LevelRegistry.BOSS_2:
                return new StoryEntry(
                        "Threat Report // Fracture Dreadnought",
                        "The Fracture Dreadnought is built to survive direct assaults. Its defensive shield cycles during combat, reducing incoming damage and forcing you to attack during exposed windows."
                );
            case LevelRegistry.BOSS_3:
                return new StoryEntry(
                        "Threat Report // Void Cruiser",
                        "The final cruiser waits at the end of the Void Belt. Its homing missiles will keep correcting toward your ship, so keep moving and finish the fight before the tempo overwhelms you."
                );
            default:
                return null;
        }
    }

    private StoryEntry getBossVictoryStory(int bossSceneId)
    {
        switch(bossSceneId)
        {
            case LevelRegistry.BOSS_1:
                return new StoryEntry(
                        "Victory Report // Halo Cruiser Destroyed",
                        "The Halo Cruiser has fallen, and the first defense ring is broken. Return to the shop, reinforce the ship, and prepare for the fractured sector ahead. Stronger enemy formations are already moving through the debris field."
                );
            case LevelRegistry.BOSS_2:
                return new StoryEntry(
                        "Victory Report // Fracture Dreadnought Destroyed",
                        "The Fracture Dreadnought is silent. Its shield core has collapsed, opening the route toward the Void Ring. Return to the shop for final upgrades; the last enemy line will not give you time to recover."
                );
            case LevelRegistry.BOSS_3:
                return new StoryEntry(
                        "Final Report // Void Cruiser Destroyed",
                        "The Void Cruiser has been eliminated. The command signal protecting the planet is gone, and the IronHalo campaign is complete. Return to base with the ship still burning, but victorious."
                );
            default:
                return null;
        }
    }

    private String getSceneDisplayName(int sceneId)
    {
        switch(sceneId)
        {
            case LevelRegistry.LEVEL_1:
                return "Halo Ring";
            case LevelRegistry.LEVEL_2:
                return "Fracture Ring";
            case LevelRegistry.LEVEL_3:
                return "Void Ring";
            default:
                return levelRegistry.getSceneName(sceneId);
        }
    }
}