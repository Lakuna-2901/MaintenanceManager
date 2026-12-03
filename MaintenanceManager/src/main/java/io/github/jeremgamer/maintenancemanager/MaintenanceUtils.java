package io.github.jeremgamer.maintenancemanager;

import java.io.File;
import java.lang.management.ManagementFactory;
import com.sun.management.OperatingSystemMXBean;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.apache.commons.compress.archivers.ArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

public abstract class MaintenanceUtils {

	private static boolean backingUp = false;
	private static ArrayList<String> disabledPlugins = new ArrayList<String>();


	public static Plugin getPluginIgnoreCase(final String pluginName) {
		for(final Plugin plugin : Bukkit.getPluginManager().getPlugins()) {
			if(plugin.getName().equalsIgnoreCase(pluginName)) {
				return plugin;
			}
		}
		return null;
	}

	public static void disablePlugin(final String... toDisable) {
		Bukkit.getScheduler().scheduleSyncDelayedTask(MaintenanceManager.getInstance(), new Runnable() {

			@Override
			public void run() {
				MaintenanceManager.getInstance().getLogger().info("Disabling plugins...");
				PluginManager pm = Bukkit.getPluginManager();
				for ( String name : toDisable ) {
					try {
						Plugin plugin = pm.getPlugin(name);
						pm.disablePlugin(plugin);
						disabledPlugins.add(plugin.getName());
					} catch (NullPointerException e1) {
						MaintenanceManager.getInstance().getLogger().severe( "No plugin named " + name + " to disable!" );
					}
				}
			}

		}, 1L);
	}

	public static void enablePlugin(CommandSender sender , final String toEnable) {
		try {
			Plugin plugin = getPluginIgnoreCase(toEnable);
			Bukkit.getPluginManager().enablePlugin(plugin);
			disabledPlugins.remove(plugin.getName());
			MaintenanceManager.getInstance().getCustomConfig().set("disabledPlugins", disabledPlugins);            	 
			MaintenanceManager.getInstance().saveConfig();
			sender.sendMessage( MaintenanceManager.getInstance().getCustomConfig().getString("pluginEnabled").replaceAll("&", "§").replaceAll("<plugin>", plugin.getName()) );
		} catch (NullPointerException e1) {
			sender.sendMessage(MaintenanceManager.getInstance().getCustomConfig().getString("pluginManagementArgumentErrorEnable").replaceAll("&", "§"));
		}
	}

	public static void disablePlugin(CommandSender sender , final String toDisable) {
		try {
			Plugin plugin = getPluginIgnoreCase(toDisable);
			Bukkit.getPluginManager().disablePlugin(plugin);
			disabledPlugins.add(plugin.getName());
			MaintenanceManager.getInstance().getCustomConfig().set("disabledPlugins", disabledPlugins);            	 
			MaintenanceManager.getInstance().saveConfig();
			sender.sendMessage( MaintenanceManager.getInstance().getCustomConfig().getString("pluginDisabled").replaceAll("&", "§").replaceAll("<plugin>", plugin.getName()) );
		} catch (NullPointerException e1) {
			sender.sendMessage(MaintenanceManager.getInstance().getCustomConfig().getString("pluginManagementArgumentErrorDisable").replaceAll("&", "§"));
		}
	}

	public static void backup(final CommandSender sender) {
		if (backingUp == false) {
			backingUp = true;
			String folderPath = new File("").getAbsolutePath() + "/backups/";
			File folder = new File(folderPath);
			if (!folder.exists()) {
				if (folder.mkdir())
					MaintenanceManager.getInstance().getLogger().info("Backup folder created!");
				else
					MaintenanceManager.getInstance().getLogger().warning("Failed to create backup folder...");
			}

			MaintenanceManager.getInstance().getServer().broadcastMessage( MaintenanceManager.getInstance().getCustomConfig().getString("backingUpMessage").replaceAll("&", "§") );
			MaintenanceManager.getInstance().getLogger().info("Backing up...");


			MaintenanceManager.getInstance().getServer().dispatchCommand(MaintenanceManager.getInstance().getServer().getConsoleSender(), "save-all");
			MaintenanceManager.getInstance().getServer().dispatchCommand(MaintenanceManager.getInstance().getServer().getConsoleSender(), "save-off");

			Bukkit.getScheduler().runTaskAsynchronously(MaintenanceManager.getInstance(), new Runnable() {

				@Override
				public void run() {
					if(sender != null)
						sender.sendMessage( MaintenanceManager.getInstance().getCustomConfig().getString("backupSuccess").replaceAll("&", "§") );

					MaintenanceManager.getInstance().getServer().dispatchCommand(MaintenanceManager.getInstance().getServer().getConsoleSender(), "save-on");
					backingUp = false;
				}
				
			});
			backupProcess();

		} else {
			if(sender != null)
				sender.sendMessage( MaintenanceManager.getInstance().getCustomConfig().getString("alreadyBackingUp").replaceAll("&", "§") );
		}
	}

	private static void backupProcess()  {

		Calendar cal = Calendar.getInstance();
		DateFormat dateFormat = new SimpleDateFormat("yyyy MM dd - HH mm ss");
		String zipFile = new File("").getAbsolutePath() + "/backups/" + dateFormat.format(cal.getTime()) + ".zip";
		File zip = new File(zipFile);
		String srcDir = new File("").getAbsolutePath();

		try {

			try {
				zip.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}

			File dir = new File(srcDir);

			List<File> filesList = (List<File>) FileUtils.listFilesAndDirs(dir, TrueFileFilter.INSTANCE, TrueFileFilter.INSTANCE);
			File[] files = filesList.toArray(new File[filesList.size()]);


			OutputStream out = new FileOutputStream(zip);
			ArchiveOutputStream zipOutput = new ZipArchiveOutputStream(out);
			String filePath;

			for (int i = 0; i < files.length; i++) {
				if (files[i].isDirectory()) {

				} else  if (files[i].getAbsolutePath().contains(new File("").getAbsolutePath() + "\\backups\\")){

				} else {

					filePath = files[i].getAbsolutePath().substring(srcDir.length() + 1);

					try {	
						ZipArchiveEntry entry = new ZipArchiveEntry(filePath);
						entry.setSize(new File(files[i].getAbsolutePath()).length());
						zipOutput.putArchiveEntry(entry);
						IOUtils.copy(new FileInputStream(files[i].getAbsolutePath()), zipOutput); 
						zipOutput.closeArchiveEntry();
					} catch (IOException e) {
						e.printStackTrace();
					}
				}				
			}
			zipOutput.finish();  
			zipOutput.close();  
			out.close(); 
		} catch (IOException ioe) {
			ioe.printStackTrace();
		} catch (IllegalArgumentException iae) {    			
			iae.printStackTrace();
		}


		MaintenanceManager.getInstance().getLogger().info("Backup success!");
	}

// Port: SIGAR (discontinued native library, natives not even bundled in the
	// upstream repo) replaced with the JDK's OperatingSystemMXBean.
	private static OperatingSystemMXBean osBean() {
		return (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
	}

	public static int getCpuUsage() {
		double load = osBean().getCpuLoad();
		if (load < 0) load = 0;
		return (int) (load * 100);
	}

	public static int getMemUsagePercent() {
		long total = osBean().getTotalMemorySize();
		long free = osBean().getFreeMemorySize();
		if (total <= 0) return 0;
		return (int) ((total - free) * 100 / total);
	}

	public static long getMemUsage() {
		long used = osBean().getTotalMemorySize() - osBean().getFreeMemorySize();
		return used / 1024 / 1024;
	}

}
