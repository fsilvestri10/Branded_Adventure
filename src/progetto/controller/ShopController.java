package progetto.controller;

import progetto.model.Player;
import progetto.model.Shop;
import progetto.view.ShopPanel;

//CONTROLLER: gestisce gli acquisti del player
public class ShopController {
	
	private Runnable onExit;
	
	public ShopController(ShopPanel panel, Player player, Shop shop, Runnable onExit) {
		
	    this.onExit = onExit;
	    
	    panel.setPlayerGold(player.getGold());
	    panel.setItems(shop.getItems());

	    panel.setOnBuy(index -> {
	        if (!shop.buy(index, player)) {
	            panel.drawNoGoldLabel();
	        }

	        panel.setPlayerGold(player.getGold());
	    });

	    panel.setOnExit(() -> {
	        this.onExit.run();
	    });
	}
}
