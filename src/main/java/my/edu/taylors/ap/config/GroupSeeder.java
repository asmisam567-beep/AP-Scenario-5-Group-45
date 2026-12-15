package my.edu.taylors.ap.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public final class GroupSeeder {

    static final long SEED_BASE = 66_704L * 1_009L;
    private static final String TOKEN_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private GroupSeeder() { }

    public static GroupProfile profileFor(int groupNumber) {
        if (groupNumber < 1 || groupNumber > 99) {
            throw new IllegalArgumentException("Group number must be between 1 and 99, got " + groupNumber);
        }
        Scenario scenario = Scenario.values()[(groupNumber - 1) % Scenario.values().length];
        Random r = new Random(SEED_BASE + groupNumber);
        Map<String, Integer> p = new LinkedHashMap<>();
        switch (scenario) {
            case KOPITIAM -> {
                p.put("T", 1800 + 10 * r.nextInt(180));          
                p.put("N", 3 + r.nextInt(4));                     
                p.put("H", 510 + 15 * r.nextInt(3));              
                p.put("S", 5 + r.nextInt(4));                     
            }
            case MAKERSPACE -> {
                p.put("B", 24 + 12 * r.nextInt(5));               
                p.put("C", 2 + r.nextInt(3));                     
                p.put("F", 20 + 5 * r.nextInt(9));                
            }
            case ROOMS -> {
                p.put("W", 1 + r.nextInt(5));                     
                p.put("L", 2 + r.nextInt(3));                     
                p.put("P", 80 + 5 * r.nextInt(4));                
                int[] lead = {2, 4, 6, 12, 24};
                p.put("A", lead[r.nextInt(lead.length)]);         
            }
            case GROOMING -> {
                int large = 13 + r.nextInt(4);                    
                p.put("LF", large);
                p.put("XF", large + 3);                           
                p.put("X", 1000 + 500 * r.nextInt(5));            
                p.put("D", 5 + r.nextInt(11));                    
            }
            case TEXTBOOKS -> {
                p.put("Y", 8 + r.nextInt(8));                     
                p.put("Z", 10 + 5 * r.nextInt(3));                
                p.put("F", 500 + 100 * r.nextInt(6));             
                p.put("P", 3 + r.nextInt(5));                     
            }
        }
        StringBuilder token = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            token.append(TOKEN_ALPHABET.charAt(r.nextInt(TOKEN_ALPHABET.length())));
        }
        return new GroupProfile(groupNumber, scenario, p, token.toString());
    }

    public static void main(String[] args) {
        if (args.length == 3 && args[0].equals("--csv")) {
            int from = Integer.parseInt(args[1]);
            int to = Integer.parseInt(args[2]);
            System.out.println("group,scenario,watermark,params");
            for (int g = from; g <= to; g++) {
                GroupProfile gp = profileFor(g);
                System.out.println(gp.groupCode() + "," + gp.scenario().id() + "," + gp.watermarkId() + ",\""
                        + gp.params().toString().replace("{", "").replace("}", "") + "\"");
            }
            return;
        }
        int group = args.length > 0 ? Integer.parseInt(args[0]) : AppConfig.load().groupNumber();
        GroupProfile gp = profileFor(group);
        System.out.println("Group      : " + gp.groupCode());
        System.out.println("Scenario   : " + gp.scenario().id() + " - " + gp.scenario().title());
        System.out.println("Watermark  : " + gp.watermarkId());
        System.out.println("House rules:");
        int i = 1;
        for (String rule : HouseRules.forProfile(gp)) {
            System.out.println("  " + (i++) + ". " + rule);
        }
    }
}
