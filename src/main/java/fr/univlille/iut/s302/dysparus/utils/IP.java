package fr.univlille.iut.s302.dysparus.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * Classe utilitaire pour les opérations liées aux adresses IP.
 */
public class IP {
    /**
     * Tente de trouver et de retourner l'adresse IPv4 locale de la machine.
     * Cette méthode parcourt les interfaces réseau, en ignorant les interfaces
     * de bouclage (loopback), virtuelles ou inactives, pour trouver une adresse IPv4 non locale.
     * @return Une chaîne de caractères représentant l'adresse IPv4 locale, ou null si aucune n'est trouvée.
     */
    public static String getLocalIPv4() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                // Ignore loopback, interface éteinte, ou virtuelle
                if (iface.isLoopback() || !iface.isUp() || iface.getDisplayName().contains("Virtual"))
                    continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();

                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // si rien trouvé
    }
}
