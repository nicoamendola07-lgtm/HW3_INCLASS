package edu.monmouth.hw3;
import java.io.*;
import java.util.*;
import edu.monmouth.vehicle.*;
import edu.monmouth.owner.*;

public class HW3 {

	public static void main(String[] args) {
		
		Properties prop = new Properties();
		
		// INITIALIZE property VALS
		String fileName_val="";
		String key_val_delimiter_val="";
		String owner_vehicle_delimiter_val="";
		String LogFileName_val = "";
		
		if (args.length!=HW3Constants.REQGENERALARGS) throw new IllegalArgumentException("MISSING REQ ARGS (propertires file)");
		
		//LOAD INPUT STREAM
		try (InputStream in = new FileInputStream(args[HW3Constants.PROPFILE])) {
			prop.load(in);
			
			// ASSIGN INFILE NAME  (data set file)
			fileName_val = prop.getProperty(HW3Constants.FILENAME_KEY);
			if (fileName_val==null) {
				System.err.println("Missing Data File: "+HW3Constants.FILENAME_KEY);
				System.exit(HW3Constants.REDIRECTFAILURE);
			}
			// ASSIGN KEY VAL DELIMITER
			key_val_delimiter_val = prop.getProperty(HW3Constants.KEYVALDELIMITERKEY);
			if (key_val_delimiter_val==null) {
				System.err.println("Missing Key/Val Delimiter: "+HW3Constants.KEYVALDELIMITERKEY);
				System.exit(HW3Constants.REDIRECTFAILURE);
			}
			// ASSIGN OWNER VEHICLE  DELIMITER
			owner_vehicle_delimiter_val = prop.getProperty(HW3Constants.OWNERVEHICLEDELIMITERKEY);
			if (owner_vehicle_delimiter_val==null) {
				System.err.println("Missing Owner/Vehciel Delimiter: "+HW3Constants.OWNERVEHICLEDELIMITERKEY);
				System.exit(HW3Constants.REDIRECTFAILURE);
			}
			
			LogFileName_val = prop.getProperty(HW3Constants.LOGFILENAMEKEY);
			if (LogFileName_val==null) {
				System.err.println("Missing Outfile: "+HW3Constants.LOGFILENAMEKEY);
				System.exit(HW3Constants.REDIRECTFAILURE);
			}
		
		} catch (FileNotFoundException e) {
			System.err.println("Cannot locate properties file: "+e.getMessage());
			e.printStackTrace();
			System.exit(HW3Constants.REDIRECTFAILURE);
		} catch (IOException e) {
			System.err.println("Cannot locate properties file: "+e.getMessage());
			e.printStackTrace();
			System.exit(HW3Constants.REDIRECTFAILURE);
		} catch (ArrayIndexOutOfBoundsException e) {
			System.err.println("Cannot locate properties file: "+e.getMessage());
			e.printStackTrace();
			System.exit(HW3Constants.REDIRECTFAILURE);
		}
		
		//REDIRECT STDERR & STDOUT to logfile
		initialize(LogFileName_val);
		/*
		 * note that I initially accidentally coded my program
		 * where logFile is a property, so this is the 
		 * earliest i'll be able to redirect stdout & err
		 * (given i have to obtain from prop file in try/catch block)
		 */
		
		//PRINT ALL PROPERTIES -- key + val
		prop.list(System.out);
		System.out.println();
		
		//CREATE HASHMAP
		Map<Owner,Vehicle> ownersAndVehicles = new HashMap<>();
	
		//OPEN THE DATA FILE & LOOP THRU EACH LINE
		try (Scanner sc = new Scanner(new FileInputStream(fileName_val))) {
			while (sc.hasNextLine()) {
				//Trim + check if empty
				String line = sc.nextLine().trim();
				if (line.isEmpty()) continue; 
				
				//SPLIT OWNER & VEHICLE (check #parts)
				String[] ownerVsVehicle = line.split(owner_vehicle_delimiter_val);
				if (ownerVsVehicle.length != HW3Constants.NUM_OWNERVSVEHICLE) {
					System.err.println("Incomplete Line!");
					continue;
				}
				
				//SPLIT OWNER AT DELIMITER (check #parts)
				String[] ownerDetails = ownerVsVehicle[HW3Constants.OWNERINFO].split(key_val_delimiter_val);
				if (ownerDetails.length != HW3Constants.REQ_OWNER_ARGS) {
					System.err.println("Incomplete owner details!");
					continue;
				}
				
				//SPLIT VEHICLE AT DELIMITER (check #parts)
				String[] vehicleDetails = ownerVsVehicle[HW3Constants.VEHICLEINFO].split(key_val_delimiter_val);
				if (vehicleDetails.length != HW3Constants.REQ_VEHICLE_ARGS) {
					System.err.println("Incomplete vehicle details!");
					continue;
				}
				
				// TRY TO BUILD OWNER
				Owner newOwner=null;
				try {
					String name = ownerDetails[HW3Constants.OWNER_NAME].trim();
					int yearOfBirth = Integer.parseInt(ownerDetails[HW3Constants.OWNER_YOB]);
					newOwner = new Owner(name,yearOfBirth);
				} catch (OwnerException e) {
					System.err.println("Skipping bad line! "+e.getMessage());
				}
				
				Vehicle newVehicle=null;
				try {
					char c = vehicleDetails[HW3Constants.VEHICLETYPE].trim().charAt(0);
					PowerTypes pt = PowerTypes.fromString(vehicleDetails[HW3Constants.VEHICLEPOWERSOURCE].trim());
					int val = Integer.parseInt(vehicleDetails[HW3Constants.VEHICLEVAL].trim());
					
					if (c=='c') newVehicle = new Car(pt,val);
					else if (c=='b') newVehicle = new Boat(pt,val);
					else System.err.println("Unknown type");
				} catch (CarException | BoatException | NumberFormatException | StringIndexOutOfBoundsException e) {
					System.err.println("Skipping bad line "+e.getMessage());
				}
				
				if (newOwner != null && newVehicle != null) ownersAndVehicles.put(newOwner, newVehicle);
				
			}//while -- (file has more data)
			
		} catch (FileNotFoundException ioe) {
			System.err.println("Couldn't locate the data file: "+fileName_val);
			System.exit(HW3Constants.REDIRECTFAILURE);
		}
		
		//PRINT HASHMAP DETAILS
		System.out.println("Total Pairs Mapped: "+ownersAndVehicles.size());
		for (Map.Entry<Owner, Vehicle> entry:ownersAndVehicles.entrySet()) {
			System.out.println("Key: "+entry.getKey()+ " Value: "+entry.getValue());
		}
		
		//MAKE REAL & FAKE OWNERS
		Owner exists=null, DNE=null;
		try {
			exists = new Owner("Alan Turing",1912); 
			DNE = new Owner("Nico A",2007);
		} catch (OwnerException e) {
			System.err.println("Cannot make owner "+e.getMessage());
		}
		
		System.out.println("\nREAL OWNER:");
		//SEARCH & REMOVE REAL OWNER
		System.out.println(ownersAndVehicles.containsKey(exists));
		System.out.println(ownersAndVehicles.remove(exists));
		
		System.out.println("\nFAKE OWNER: ");
		//SEARCH & REMOVE FAKE OWNER
		System.out.println(ownersAndVehicles.containsKey(DNE));
		System.out.println(ownersAndVehicles.remove(DNE));
		
		//MAKE AN EQUQAL OWNER TO COMPARE WITH
		Owner meAgain=null;
		try {
			meAgain = new Owner("Nico A",2007);
		} catch (OwnerException e) {
			System.out.println("Cannot make owner "+e.getMessage());
		}
		
		//COMPARE EQUAL OWNERS 
		System.out.println("\nEquals Method: "+DNE.equals(meAgain));
		System.out.println("Both HashCodes: "+DNE.hashCode()+" "+meAgain.hashCode());
		
		//COMPARE DIFFERENT OWNERS
		System.out.println("\nEquals Method: "+DNE.equals(exists));
		System.out.println("Both HashCodes: "+DNE.hashCode()+" "+exists.hashCode());
		
		/*
		 * ASSIGNMENT3 PART2
		 */
		System.out.println("\nPART 2:");
		final int NUMOWNERS = ownersAndVehicles.keySet().size();
		
		//CREATE ARRAY DEQUE THAT HOUSES .size() num of owners
		Deque<Owner> ownerHouse = new ArrayDeque<>(NUMOWNERS);
		
		//ADD KEYS TO DEQUE
		for (Owner key:ownersAndVehicles.keySet()) {
			ownerHouse.push(key);
		}//for -- (key in ownerVehicle hashmap) 
		
		//PRINTS KEYS + VALUES USING SIMILAR METHOD ^
		for (Map.Entry<Owner,Vehicle> entry:ownersAndVehicles.entrySet()) {
				System.out.println(entry.getKey()+" >> "+entry.getValue());
		}//for -- (key+value in ownerVehicle hashmap)
		
		System.out.println();
		
		//PRINT+POP FROM DEQUE
		try {
			for (Owner owner:ownerHouse) {
				System.out.println(owner);
				ownerHouse.pop();
			}//for -- (owner in deque)
		} catch (NoSuchElementException e) {
			System.err.println("Cannot pop from empty list!");
		}
		
	}//main
	
	public static void initialize(String LogFileName_val) {
		try {
			PrintStream st = new PrintStream(LogFileName_val);
			//System.setOut(st);
			System.setErr(st);
		} catch (FileNotFoundException ioe) {
			System.err.println("Cannot redirect stderr & stdout: "+ioe.getMessage());
			ioe.printStackTrace();
			System.exit(HW3Constants.REDIRECTFAILURE);
		} catch (ArrayIndexOutOfBoundsException e) {
			System.err.println("Cannot redirect stderr & stdout: "+e.getMessage());
			e.printStackTrace();
			System.exit(HW3Constants.REDIRECTFAILURE);
		}
	}
	
}//class
