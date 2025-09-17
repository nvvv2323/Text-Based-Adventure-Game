import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("Welcome to the Grand Adventure Collection!");

        Map<String, Map<String, Object>> allStories = createAllStories();

        System.out.println("Choose a story to begin:");
        for (String storyId : allStories.keySet()) {
            Map<String, Object> storyData = allStories.get(storyId);
            System.out.println(storyId + ". " + storyData.get("name"));
        }

        Scanner scanner = new Scanner(System.in);
        Map<String, Object> selectedStoryData;

        while (true) {
            System.out.print("\nEnter your choice: ");
            String storyChoice = scanner.nextLine().trim();

            if (allStories.containsKey(storyChoice)) {
                selectedStoryData = allStories.get(storyChoice);
                break;
            } else {
                System.out.println("Invalid choice. Please choose a valid story number.");
            }
        }

        playGame(selectedStoryData, scanner);
        scanner.close();
    }

    // This method handles the main game logic
    public static void playGame(Map<String, Object> storyData, Scanner scanner) {
        String currentLocation = (String) storyData.get("start");
        List<String> inventory = new ArrayList<>();

        System.out.println((String) storyData.get("intro"));

        while (true) {
            // Get location details from the story data
            Map<String, Object> locationInfo = (Map<String, Object>) ((Map) storyData.get("locations")).get(currentLocation);

            // Print location info
            System.out.println("\n--- " + currentLocation.replace("_", " ").toUpperCase() + " ---");
            System.out.println((String) locationInfo.get("description"));

            // Check for a win condition defined in the story data
            String winConditionLocation = (String) storyData.get("win_location");
            String winConditionItem = (String) storyData.get("win_item");

            if (currentLocation.equals(winConditionLocation) && inventory.contains(winConditionItem)) {
                System.out.println("\n" + (String) storyData.get("win_message"));
                break;
            }

            // Display available exits
            Map<String, String> exits = (Map<String, String>) locationInfo.get("exits");
            System.out.println("Available exits: " + String.join(", ", exits.keySet()));

            // Display items
            List<String> items = (List<String>) locationInfo.get("items");
            if (!items.isEmpty()) {
                System.out.println("You see the following items: " + String.join(", ", items));
            }

            // Get user input
            System.out.print("> ");
            String playerCommand = scanner.nextLine().toLowerCase().trim();
            String[] commandWords = playerCommand.split(" ", 2);

            String action = commandWords[0];
            String target = commandWords.length > 1 ? commandWords[1] : "";

            if (action.equals("go")) {
                if (exits.containsKey(target)) {
                    currentLocation = exits.get(target);
                } else {
                    System.out.println("You can't go that way.");
                }
            } else if (action.equals("take")) {
                if (items.contains(target)) {
                    inventory.add(target);
                    items.remove(target);
                    System.out.println("You took the " + target + ".");
                    System.out.println("Your inventory: " + String.join(", ", inventory));
                } else {
                    System.out.println("There is no " + target + " here.");
                }
            } else if (action.equals("inventory") || action.equals("i")) {
                if (!inventory.isEmpty()) {
                    System.out.println("Your inventory: " + String.join(", ", inventory));
                } else {
                    System.out.println("Your inventory is empty.");
                }
            } else if (action.equals("look")) {
                System.out.println((String) locationInfo.get("description"));
                if (!items.isEmpty()) {
                    System.out.println("You see the following items: " + String.join(", ", items));
                }
            } else if (action.equals("help")) {
                System.out.println("Commands: go [direction], take [item], look, inventory, quit");
            } else if (action.equals("quit")) {
                System.out.println("Goodbye! Thanks for playing.");
                break;
            } else {
                System.out.println("I don't understand that command. Type 'help' for a list of commands.");
            }
        }
    }

    // This method holds all the stories in a single data structure
    public static Map<String, Map<String, Object>> createAllStories() {
        Map<String, Map<String, Object>> allStories = new HashMap<>();

        // Story 1: The Spooky House
        Map<String, Object> spookyHouse = new HashMap<>();
        spookyHouse.put("name", "The Spooky House");
        spookyHouse.put("start", "entrance");
        spookyHouse.put("intro", "You stand before a creepy old house. A storm is coming. You must find a way to escape!");
        spookyHouse.put("win_location", "end_of_hall");
        spookyHouse.put("win_item", "note");
        spookyHouse.put("win_message", "Congratulations! You found the secret note and won the Spooky House game!");
        Map<String, Map<String, Object>> spookyLocations = new HashMap<>();
        spookyLocations.put("entrance", createLocation("You are at the entrance of a spooky house. The front door is slightly ajar. You can go inside.", Map.of("inside", "foyer"), List.of()));
        spookyLocations.put("foyer", createLocation("You are in a dusty foyer. A staircase leads up. There is a strange glow coming from the living room.", Map.of("upstairs", "upstairs_landing", "living_room", "living_room"), List.of()));
        spookyLocations.put("upstairs_landing", createLocation("You are on an upstairs landing. A strong wind rattles the windows. The hallway continues.", Map.of("downstairs", "foyer", "hallway", "hallway"), List.of()));
        spookyLocations.put("living_room", createLocation("You enter the living room. The strange glow comes from a crystal on the mantelpiece. The door slams shut behind you!", Map.of(), List.of("crystal")));
        spookyLocations.put("hallway", createLocation("The hallway is dark. You hear a sound coming from the end of the hall.", Map.of("back", "upstairs_landing", "end_of_hall", "end_of_hall"), List.of()));
        spookyLocations.put("end_of_hall", createLocation("You reach the end of the hall. There is a ghost waiting for you! You found a secret note!", Map.of("back", "hallway"), List.of("note")));
        spookyHouse.put("locations", spookyLocations);
        allStories.put("1", spookyHouse);

        // Story 2: The Lost Temple
        Map<String, Object> lostTemple = new HashMap<>();
        lostTemple.put("name", "The Lost Temple");
        lostTemple.put("start", "jungle_clearing");
        lostTemple.put("intro", "You are a famous archaeologist. Your goal is to find the ancient relic inside the Lost Temple!");
        lostTemple.put("win_location", "temple_entrance");
        lostTemple.put("win_item", "tablet");
        lostTemple.put("win_message", "Congratulations! You found the ancient tablet and won the Lost Temple game!");
        Map<String, Map<String, Object>> templeLocations = new HashMap<>();
        templeLocations.put("jungle_clearing", createLocation("You are in a jungle clearing. A stone temple entrance lies to the east. The jungle stretches to the north.", Map.of("east", "temple_entrance", "north", "dense_jungle"), List.of()));
        templeLocations.put("dense_jungle", createLocation("You are in the dense jungle. Vines hang everywhere. You must turn back.", Map.of("south", "jungle_clearing"), List.of()));
        templeLocations.put("temple_entrance", createLocation("You are at the entrance to a stone temple. The air is cold and still. A heavy stone tablet is on the ground.", Map.of("west", "jungle_clearing", "inside", "main_chamber"), List.of("tablet")));
        templeLocations.put("main_chamber", createLocation("You are in the main chamber of the temple. A large pedestal sits in the center. The light outside is fading.", Map.of("outside", "temple_entrance"), List.of()));
        lostTemple.put("locations", templeLocations);
        allStories.put("2", lostTemple);

        // Story 3: The Space Station
        Map<String, Object> spaceStation = new HashMap<>();
        spaceStation.put("name", "The Space Station");
        spaceStation.put("start", "airlock");
        spaceStation.put("intro", "You wake up in an airlock. The ship is on emergency power. You must find the keycard to escape!");
        spaceStation.put("win_location", "escape_pod");
        spaceStation.put("win_item", "keycard");
        spaceStation.put("win_message", "Congratulations! You have the keycard and have escaped the space station!");
        Map<String, Map<String, Object>> spaceLocations = new HashMap<>();
        spaceLocations.put("airlock", createLocation("You are in the airlock. The main corridor is to the east. All the lights are red.", Map.of("east", "main_corridor"), List.of()));
        spaceLocations.put("main_corridor", createLocation("You are in the main corridor. The command center is to the north. The escape pods are to the south.", Map.of("north", "command_center", "south", "escape_pod", "back", "airlock"), List.of()));
        spaceLocations.put("command_center", createLocation("You enter the command center. The screens are all flashing red. The keycard is on the captain's chair.", Map.of("south", "main_corridor"), List.of("keycard")));
        spaceLocations.put("escape_pod", createLocation("The escape pod bay is empty. You can see your pod, but its locked. You need a keycard to board.", Map.of("north", "main_corridor"), List.of()));
        spaceStation.put("locations", spaceLocations);
        allStories.put("3", spaceStation);

        // Story 4: The Castle Dungeon
        Map<String, Object> castleDungeon = new HashMap<>();
        castleDungeon.put("name", "The Castle Dungeon");
        castleDungeon.put("start", "cell");
        castleDungeon.put("intro", "You are locked in a cold, stone cell. The only light comes from a torch down the hall. You must escape!");
        castleDungeon.put("win_location", "castle_gate");
        castleDungeon.put("win_item", "key");
        castleDungeon.put("win_message", "You found the key, opened the gate, and escaped the dungeon!");
        Map<String, Map<String, Object>> castleLocations = new HashMap<>();
        castleLocations.put("cell", createLocation("You are in a cell. The door is to the west.", Map.of("west", "hallway"), List.of()));
        castleLocations.put("hallway", createLocation("The hallway is dark. There is a guard's room to the north and a locked gate to the south.", Map.of("east", "cell", "north", "guard_room", "south", "castle_gate"), List.of()));
        castleLocations.put("guard_room", createLocation("The guard's room is empty. The guard left a key on the table.", Map.of("south", "hallway"), List.of("key")));
        castleLocations.put("castle_gate", createLocation("The castle gate is locked. You need a key to open it.", Map.of("north", "hallway"), List.of()));
        castleDungeon.put("locations", castleLocations);
        allStories.put("4", castleDungeon);

        // Story 5: The Magic Forest
        Map<String, Object> magicForest = new HashMap<>();
        magicForest.put("name", "The Magic Forest");
        magicForest.put("start", "forest_path");
        magicForest.put("intro", "You've wandered into a magical forest. A talking squirrel tells you to find the magic gem to get home.");
        magicForest.put("win_location", "fairy_grotto");
        magicForest.put("win_item", "gem");
        magicForest.put("win_message", "You found the magic gem and returned to your world!");
        Map<String, Map<String, Object>> magicLocations = new HashMap<>();
        magicLocations.put("forest_path", createLocation("A quiet forest path. The path goes north and east.", Map.of("north", "ancient_tree", "east", "glowing_stream"), List.of()));
        magicLocations.put("ancient_tree", createLocation("A massive tree with a hole in its trunk.", Map.of("south", "forest_path"), List.of("gem")));
        magicLocations.put("glowing_stream", createLocation("A stream with water that glows. The stream leads to a grotto.", Map.of("west", "forest_path", "north", "fairy_grotto"), List.of()));
        magicLocations.put("fairy_grotto", createLocation("A beautiful grotto filled with fairies. You feel a strange energy here.", Map.of("south", "glowing_stream"), List.of()));
        magicForest.put("locations", magicLocations);
        allStories.put("5", magicForest);

        // Story 6: The Submarine
        Map<String, Object> submarine = new HashMap<>();
        submarine.put("name", "The Lost Submarine");
        submarine.put("start", "control_room");
        submarine.put("intro", "The submarine you are on has lost power. You must restore it to escape!");
        submarine.put("win_location", "reactor_room");
        submarine.put("win_item", "power_core");
        submarine.put("win_message", "You found the power core and restored power! The submarine is now operational!");
        Map<String, Map<String, Object>> submarineLocations = new HashMap<>();
        submarineLocations.put("control_room", createLocation("You are in the control room. The lights are out. The crew quarters are to the south.", Map.of("south", "crew_quarters"), List.of()));
        submarineLocations.put("crew_quarters", createLocation("The crew quarters are messy. There is a maintenance hatch to the east.", Map.of("north", "control_room", "east", "reactor_room"), List.of()));
        submarineLocations.put("reactor_room", createLocation("You are in the reactor room. The emergency light shows a broken panel. You see a power core lying on the floor.", Map.of("west", "crew_quarters"), List.of("power_core")));
        submarine.put("locations", submarineLocations);
        allStories.put("6", submarine);

        // Story 7: The Forbidden Library
        Map<String, Object> library = new HashMap<>();
        library.put("name", "The Forbidden Library");
        library.put("start", "reading_room");
        library.put("intro", "You have broken into the forbidden section of the library. You need to find the book of ancient spells.");
        library.put("win_location", "forbidden_archives");
        library.put("win_item", "spell_book");
        library.put("win_message", "You found the book of ancient spells and completed your quest!");
        Map<String, Map<String, Object>> libraryLocations = new HashMap<>();
        libraryLocations.put("reading_room", createLocation("You are in the main reading room. A set of heavy doors leads east.", Map.of("east", "grand_hall"), List.of()));
        libraryLocations.put("grand_hall", createLocation("The grand hall is lined with books. A ladder leads to a balcony. A passage is to the north.", Map.of("west", "reading_room", "north", "forbidden_archives", "up", "balcony"), List.of()));
        libraryLocations.put("balcony", createLocation("The balcony overlooks the grand hall. You see the spell book on a high shelf below.", Map.of("down", "grand_hall"), List.of("spell_book")));
        libraryLocations.put("forbidden_archives", createLocation("You have entered the Forbidden Archives. The book you seek is not here. You should look elsewhere.", Map.of("south", "grand_hall"), List.of()));
        library.put("locations", libraryLocations);
        allStories.put("7", library);

        // Story 8: The Lost Gold Mine
        Map<String, Object> goldMine = new HashMap<>();
        goldMine.put("name", "The Lost Gold Mine");
        goldMine.put("start", "mine_entrance");
        goldMine.put("intro", "You found a map to a lost gold mine. Your goal is to find the hidden gold nugget.");
        goldMine.put("win_location", "main_shaft");
        goldMine.put("win_item", "nugget");
        goldMine.put("win_message", "You found the hidden gold nugget! You are rich!");
        Map<String, Map<String, Object>> mineLocations = new HashMap<>();
        mineLocations.put("mine_entrance", createLocation("You are at the entrance of a dark gold mine. The tunnel leads north.", Map.of("north", "main_tunnel"), List.of()));
        mineLocations.put("main_tunnel", createLocation("The main tunnel is full of carts. A side tunnel leads east. The mine shaft is to the north.", Map.of("south", "mine_entrance", "east", "side_tunnel", "north", "main_shaft"), List.of()));
        mineLocations.put("side_tunnel", createLocation("This side tunnel is narrow. You find a rusty pickaxe.", Map.of("west", "main_tunnel"), List.of("pickaxe")));
        mineLocations.put("main_shaft", createLocation("You are in the main shaft. The ceiling is unstable. You see a glint of gold!", Map.of("south", "main_tunnel"), List.of("nugget")));
        goldMine.put("locations", mineLocations);
        allStories.put("8", goldMine);

        return allStories;
    }

    // Helper method to simplify location creation
    private static Map<String, Object> createLocation(String description, Map<String, String> exits, List<String> items) {
        Map<String, Object> location = new HashMap<>();
        location.put("description", description);
        location.put("exits", new HashMap<>(exits));
        location.put("items", new ArrayList<>(items));
        return location;
    }
}