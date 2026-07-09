package PaooGame.Menu;

import PaooGame.Entities.Player;
import PaooGame.Shop.*;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @class UpgradeMenu
 * @brief Displays and manages the in-game shop menu.
 *
 * This class builds the shop interface and handles the visual
 * states of all related UI elements.
 */
public class UpgradeMenu implements Menu
{
    private final JFrame parentFrame;
    private final Player player;
    private final UpgradeService upgradeService;
    private final SellService sellService;
    private final UpgradeCatalog catalog;
    private Panel rootPanel;
    private boolean mounted;
    private JLabel creditsValueLabel;
    private JLabel resourcesValueLabel;
    private JLabel selectedNameLabel;
    private JLabel selectedCostLabel;
    private EnhancedButton purchaseButton;
    private JButton sellButton;
    private EnhancedButton closeButton;
    private final Map<UpgradeEffect,JButton> itemButtons;
    private UpgradeEffect selectedUpgrade;
    private Runnable onCloseAction;
    private final String BASE="resources/ui/shop/";

    /**
     * @brief Creates a new upgrade menu.
     * @param parentFrame The parent frame on which the menu is displayed.
     * @param player The player interacting with the upgrade menu.
     * @param upgradeService Service used to handle upgrade purchases.
     * @param sellService Service used to sell player resources.
     * @param catalog Catalog containing all available upgrades.
     */
    public UpgradeMenu(JFrame parentFrame,Player player,UpgradeService upgradeService,SellService sellService,UpgradeCatalog catalog)
    {
        this.parentFrame=parentFrame;
        this.player=player;
        this.upgradeService=upgradeService;
        this.sellService=sellService;
        this.catalog=catalog;
        this.itemButtons=new HashMap<>();
        this.mounted=false;
    }

    /**
     * @brief Sets the action executed when the menu is closed.
     * @param onCloseAction The action to run when the menu is closed.
     */
    public void setOnCloseAction(Runnable onCloseAction)
    {
        this.onCloseAction=onCloseAction;
    }

    public void buildUI()
    {
        itemButtons.clear();
        selectedUpgrade=null;
        rootPanel=new Panel();
        rootPanel.setBounds(0,0,parentFrame.getWidth(),parentFrame.getHeight());
        rootPanel.setPanelLayout(null);
        rootPanel.initComponent();
        rootPanel.setOpaque(false);
        bindEscapeKey();
        int frameW=parentFrame.getWidth();
        int frameH=parentFrame.getHeight();
        int panelW=915;
        int panelH=523;
        int panelX=(frameW-panelW)/2;
        int panelY=(frameH-panelH)/2;
        JLabel overlay=createImageLabel(BASE+"shop_overlay.png",0,0,frameW,frameH);
        rootPanel.add(overlay);
        JLabel panel=createImageLabel(BASE+"shop_panel.png",panelX,panelY,panelW,panelH);
        rootPanel.add(panel);
        JLabel header=createImageLabel(BASE+"shop_header.png",panelX+125,panelY+50,238,48);
        rootPanel.add(header);
        JLabel headerCredits=createImageLabel(BASE+"header_credits.png",panelX+488,panelY+20,400,130);
        rootPanel.add(headerCredits);

        creditsValueLabel=new JLabel(String.valueOf(player.getCredits()));
        creditsValueLabel.setBounds(panelX+780,panelY+60,130,40);
        creditsValueLabel.setForeground(Color.WHITE);
        creditsValueLabel.setFont(new Font("Arial",Font.BOLD,36));
        rootPanel.add(creditsValueLabel);

        resourcesValueLabel=new JLabel("Resources: "+player.getResources());
        resourcesValueLabel.setBounds(panelX+75,panelY+393,220,24);
        resourcesValueLabel.setForeground(Color.WHITE);
        resourcesValueLabel.setFont(new Font("Arial",Font.BOLD,18));
        rootPanel.add(resourcesValueLabel);

        JLabel armorHeader=createImageLabel(BASE+"header_armor.png",panelX+77,panelY+125,150,44);
        JLabel weaponsHeader=createImageLabel(BASE+"header_weapons.png",panelX+214,panelY-60,280,450);
        JLabel speedHeader=createImageLabel(BASE+"header_speed.png",panelX+480,panelY+125,150,44);
        JLabel healthHeader=createImageLabel(BASE+"header_health.png",panelX+688,panelY+125,150,44);
        JLabel fuelHeader=createImageLabel(BASE+"header_fuel.png",panelX+625,panelY+150,280,280);
        rootPanel.add(armorHeader);
        rootPanel.add(weaponsHeader);
        rootPanel.add(speedHeader);
        rootPanel.add(healthHeader);
        rootPanel.add(fuelHeader);

        closeButton=new EnhancedButton(BASE+"shop_close_button.png",BASE+"shop_close_button_hover.png",BASE+"shop_close_button_hover.png",BASE+"shop_close_button.png");
        closeButton.initComponent();
        closeButton.setBounds(panelX+70,panelY+50,52,52);
        closeButton.setSize(new Dimension(52,52));
        closeButton.setFocusable(false);
        closeButton.setFunctionality(e ->
        {
            if(onCloseAction!=null)
                onCloseAction.run();
            else hide();
        });
        rootPanel.add(closeButton);
        buildUpgradeGrid(panelX,panelY);

        sellButton=new JButton("SELL");
        sellButton.setBounds(panelX+65,panelY+415,175,46);
        sellButton.setFont(new Font("Arial",Font.BOLD,14));
        sellButton.setForeground(Color.WHITE);
        sellButton.setHorizontalAlignment(SwingConstants.CENTER);
        sellButton.setBorderPainted(false);
        sellButton.setContentAreaFilled(false);
        sellButton.setFocusPainted(false);
        sellButton.setOpaque(false);
        sellButton.setFocusable(false);
        setButtonBackground(sellButton,BASE+"shop_item_slot.png",175,46);
        sellButton.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e)
            {
                if(sellButton.isEnabled())
                    setButtonBackground(sellButton,BASE+"shop_item_slot_hover.png",175,46);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e)
            {
                if(sellButton.isEnabled())
                    setButtonBackground(sellButton,BASE+"shop_item_slot.png",175,46);
            }
        });
        sellButton.addActionListener(e ->
        {
            sellService.sellAll(player);
            refreshUI();
        });
        rootPanel.add(sellButton);
        JLabel purchaseLabel=createImageLabel(BASE+"header_purchase.png",panelX+570,panelY+308,200,300);
        rootPanel.add(purchaseLabel);
        purchaseButton=new EnhancedButton(BASE+"buy_button.png",BASE+"buy_button_hover.png",BASE+"buy_button_hover.png",BASE+"buy_button_disabled.png");
        purchaseButton.initComponent();
        purchaseButton.setBounds(panelX+745,panelY+410,95,72);
        purchaseButton.setSize(new Dimension(95,72));
        purchaseButton.setFocusable(false);
        purchaseButton.setFunctionality(e -> purchaseSelected());
        rootPanel.add(purchaseButton);

        selectedNameLabel=new JLabel("");
        selectedNameLabel.setBounds(panelX+265,panelY+415,420,24);
        selectedNameLabel.setForeground(Color.WHITE);
        selectedNameLabel.setFont(new Font("Arial",Font.BOLD,20));
        rootPanel.add(selectedNameLabel);

        selectedCostLabel=new JLabel("");
        selectedCostLabel.setBounds(panelX+265,panelY+445,300,22);
        selectedCostLabel.setForeground(new Color(80,255,255));
        selectedCostLabel.setFont(new Font("Arial",Font.BOLD,18));
        rootPanel.add(selectedCostLabel);
        rootPanel.setComponentZOrder(overlay,rootPanel.getComponentCount()-1);
        rootPanel.setComponentZOrder(panel,rootPanel.getComponentCount()-1);
        rootPanel.setComponentZOrder(header,rootPanel.getComponentCount()-2);
        rootPanel.setVisible(false);
        refreshUI();
    }

    /**
     * @brief Builds the layout of upgrade categories inside the shop panel.
     * @param panelX The horizontal position of the main shop panel.
     * @param panelY The vertical position of the main shop panel.
     */
    private void buildUpgradeGrid(int panelX,int panelY)
    {
        placeCategory(catalog.getByCategory(UpgradeCategory.ARMOR),panelX+65,panelY+173);
        placeCategory(catalog.getByCategory(UpgradeCategory.WEAPONS),panelX+265,panelY+173);
        placeCategory(catalog.getByCategory(UpgradeCategory.SPEED),panelX+465,panelY+173);
        placeCategory(catalog.getByCategory(UpgradeCategory.HEALTH),panelX+675,panelY+173);
        placeCategory(catalog.getByCategory(UpgradeCategory.FUEL),panelX+675,panelY+308);
    }

    /**
     * @brief Places all upgrade buttons belonging to one category.
     * The buttons are arranged vertically starting from the given coordinates.
     * @param upgrades The list of upgrades in the category.
     * @param x The horizontal position of the category.
     * @param startY The starting vertical position of the category.
     */
    private void placeCategory(List<UpgradeEffect> upgrades,int x,int startY)
    {
        int y=startY;
        for(UpgradeEffect effect: upgrades)
        {
            JButton button=createUpgradeButton(effect,x,y,175,46);
            itemButtons.put(effect,button);
            rootPanel.add(button);
            y+=68;
        }
    }

    private JButton createUpgradeButton(UpgradeEffect effect,int x,int y,int width,int height)
    {
        JButton button=new JButton(effect.getName());
        button.setBounds(x,y,width,height);
        button.setFont(new Font("Arial",Font.BOLD,14));
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setFocusable(false);
        setButtonBackground(button,BASE+"shop_item_slot.png",width,height);
        button.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e)
            {
                boolean owned=!effect.isRepeatable()&&player.hasUpgrade(effect.getID());
                if(selectedUpgrade!=effect&&!owned)
                    setButtonBackground(button,BASE+"shop_item_slot_hover.png",width,height);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e)
            {
                refreshSingleButton(effect,button,width,height);
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e)
            {
                boolean owned=!effect.isRepeatable()&&player.hasUpgrade(effect.getID());
                if(!owned)
                    selectUpgrade(effect);
            }
        });
        return button;
    }

    /**
     * @brief Selects an upgrade and updates the information displayed in the menu.
     * @param effect The upgrade selected by the player.
     */
    private void selectUpgrade(UpgradeEffect effect)
    {
        selectedUpgrade=effect;
        selectedNameLabel.setText(effect.getName()+" : "+effect.getDescription());
        selectedCostLabel.setText("Cost: "+effect.getCost(player)+" credits");
        refreshUI();
    }

    /**
     * @brief Attempts to purchase the currently selected upgrade.
     * If an upgrade is selected, the purchase is delegated to the upgrade service
     * and the user interface is refreshed afterward.
     */
    private void purchaseSelected()
    {
        if(selectedUpgrade==null)
            return;
        boolean purchased=upgradeService.purchase(player,selectedUpgrade);
        UpgradeEffect boughtUpgrade=selectedUpgrade;
        if(purchased&&!boughtUpgrade.isRepeatable())
        {
            selectedUpgrade=null;
            selectedNameLabel.setText("");
            selectedCostLabel.setText("");
        }
        refreshUI();
    }

    private void refreshUI()
    {
        creditsValueLabel.setText(String.valueOf(player.getCredits()));
        resourcesValueLabel.setText("Resources: "+player.getResources());
        for(Map.Entry<UpgradeEffect,JButton> entry: itemButtons.entrySet())
            refreshSingleButton(entry.getKey(),entry.getValue(),entry.getValue().getWidth(),entry.getValue().getHeight());
        sellButton.setEnabled(player.getResources()>0);
        if(selectedUpgrade==null)
        {
            selectedCostLabel.setText("");
            purchaseButton.setEnabled(false);
            rootPanel.revalidate();
            rootPanel.repaint();
            return;
        }

        selectedCostLabel.setText("Cost: "+selectedUpgrade.getCost(player)+" credits");
        purchaseButton.setEnabled(upgradeService.canPurchase(player,selectedUpgrade));
        rootPanel.revalidate();
        rootPanel.repaint();
    }

    /**
     * @brief Refreshes the visual state of a single upgrade button.
     * The button appearance changes depending on whether the upgrade is owned,
     * selected, or still available for purchase.
     * @param effect The upgrade associated with the button.
     * @param button The button to refresh.
     * @param width The width used for scaling the button background.
     * @param height The height used for scaling the button background.
     */
    private void refreshSingleButton(UpgradeEffect effect,JButton button,int width,int height)
    {
        boolean owned=!effect.isRepeatable()&&player.hasUpgrade(effect.getID());
        if(owned)
        {
            button.setText("OWNED");
            setButtonBackground(button,BASE+"shop_item_slod_owned.png",width,height);
        }
        else if(selectedUpgrade==effect)
        {
            button.setText(effect.getName());
            setButtonBackground(button,BASE+"shop_item_slot_selected.png",width,height);
        }
        else
        {
            button.setText(effect.getName());
            setButtonBackground(button,BASE+"shop_item_slot.png",width,height);
        }
    }

    private JLabel createImageLabel(String path,int x,int y,int width,int height)
    {
        JLabel label=new JLabel();
        label.setBounds(x,y,width,height);
        ImageIcon icon=new ImageIcon(path);
        Image scaled=icon.getImage().getScaledInstance(width,height,Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaled));
        label.setOpaque(false);
        return label;
    }

    private void setButtonBackground(JButton button,String path,int width,int height)
    {
        ImageIcon icon=new ImageIcon(path);
        Image scaled=icon.getImage().getScaledInstance(width,height,Image.SCALE_SMOOTH);
        button.setIcon(new ImageIcon(scaled));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.CENTER);
    }

    @Override
    public boolean renderComponents()
    {
        if(rootPanel==null)
            return false;
        if(!mounted)
        {
            parentFrame.setGlassPane(rootPanel);
            mounted=true;
        }
        refreshUI();
        rootPanel.setVisible(true);
        rootPanel.renderComponents();
        parentFrame.revalidate();
        parentFrame.repaint();
        return true;
    }

    @Override
    public boolean addComponent(UIComponent component)
    {
        if(rootPanel==null)
            return false;
        return rootPanel.addComponent(component);
    }

    @Override
    public boolean deleteComponentAtIndex(int index)
    {
        if(rootPanel==null)
            return false;
        return rootPanel.deleteComponentAtIndex(index);
    }

    @Override
    public boolean setActiveByTag(String tag, boolean active)
    {
        if(rootPanel==null)
            return false;
        return rootPanel.setActiveByTag(tag,active);
    }

    /**
     * @brief Rebuilds the shop panel after the campaign tier changes.
     */
    public void rebuildUI()
    {
        boolean wasVisible=isVisible();
        if(rootPanel!=null)
            rootPanel.setVisible(false);
        mounted=false;
        buildUI();
        if(wasVisible)
            show();
    }

    public void show()
    {
        renderComponents();
        if(rootPanel!=null)
            rootPanel.requestFocusInWindow();
    }

    public void hide()
    {
        if(rootPanel!=null)
        {
            rootPanel.setVisible(false);
            parentFrame.repaint();
        }
    }

    public boolean isVisible()
    {
        return rootPanel!=null&&rootPanel.isVisible();
    }

    /**
     * @brief Binds the Escape key to the menu close action.
     * When Escape is pressed and the menu is visible, the assigned close action
     * is executed. If no custom action exists, the menu is simply hidden.
     */
    private void bindEscapeKey()
    {
        InputMap inputMap=rootPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap=rootPanel.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),"closeShop");
        actionMap.put("closeShop",new AbstractAction()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                if(rootPanel!=null&&rootPanel.isVisible())
                {
                    if(onCloseAction!=null) onCloseAction.run();
                    else hide();
                }
            }
        });
    }
}
