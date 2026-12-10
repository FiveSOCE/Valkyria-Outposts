package gg.mira.outposts;
import org.bukkit.Material;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

final class OutpostBoostListener implements Listener {
    private final MiraOutpostsPlugin plugin;
    OutpostBoostListener(MiraOutpostsPlugin plugin){this.plugin=plugin;}
    private int extra(int amount,double multiplier){
        double value=Math.min(4096,amount*Math.max(0,multiplier-1));
        int floor=(int)value;return floor+(ThreadLocalRandom.current().nextDouble()<value-floor?1:0);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void mob(EntityDeathEvent e){
        if(e.getEntity() instanceof Player)return;
        Player p=e.getEntity().getKiller();if(p==null)return;
        double mult=plugin.localBoost(p.getUniqueId(),"mob_drops");if(mult<=1)return;
        List<ItemStack> bonus=new ArrayList<>();
        for(ItemStack item:e.getDrops()){int n=extra(item.getAmount(),mult);while(n>0){ItemStack copy=item.clone();int a=Math.min(n,copy.getMaxStackSize());copy.setAmount(a);bonus.add(copy);n-=a;}}
        e.getDrops().addAll(bonus);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void crop(BlockDropItemEvent e){
        Material m=e.getBlockState().getType();
        if(!Set.of(Material.WHEAT,Material.CARROTS,Material.POTATOES,Material.BEETROOTS,Material.NETHER_WART,Material.COCOA).contains(m))return;
        if(!(e.getBlockState().getBlockData() instanceof Ageable age)||age.getAge()!=age.getMaximumAge())return;
        double mult=plugin.localBoost(e.getPlayer().getUniqueId(),"crop_yield");if(mult<=1)return;
        Set<Material> produce=Set.of(Material.WHEAT,Material.CARROT,Material.POTATO,Material.BEETROOT,Material.NETHER_WART,Material.COCOA_BEANS);
        for(var entity:new ArrayList<>(e.getItems())){ItemStack item=entity.getItemStack();if(!produce.contains(item.getType()))continue;int n=extra(item.getAmount(),mult);while(n>0){ItemStack copy=item.clone();int a=Math.min(n,copy.getMaxStackSize());copy.setAmount(a);entity.getWorld().dropItemNaturally(entity.getLocation(),copy);n-=a;}}
    }
    @EventHandler(priority=EventPriority.HIGH)
    public void xp(PlayerExpChangeEvent e){if(e.getAmount()>0)e.setAmount((int)Math.min(Integer.MAX_VALUE,(long)e.getAmount()+extra(e.getAmount(),plugin.localBoost(e.getPlayer().getUniqueId(),"xp"))));}
}
