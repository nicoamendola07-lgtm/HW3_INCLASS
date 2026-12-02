package edu.monmouth.hw3;
import edu.monmouth.owner.*;

public class HW3Constants {
	
	// args[0]
	public static final int REQGENERALARGS=1;
	
	//PROP_FILE RELATED
	public static final String FILENAME_KEY = "InFile";
	public static final String KEYVALDELIMITERKEY = "KeyValueDelimiter";
	public static final String OWNERVEHICLEDELIMITERKEY = "DelimiterBetweenOverAndVehicle";
	public static final String LOGFILENAMEKEY = "LogFileName";
	
	//FILE RELATED
	public static final int REDIRECTFAILURE=-1;
	public static final int PROPFILE=0;
	
	public static final int NUM_OWNERVSVEHICLE = 2; //when splitting, REQ 2
	
	//OWNER RELATED 
	public static final int OWNERINFO = 0;
	public static final int REQ_OWNER_ARGS = 2;
	public static final int OWNER_NAME = 0;
	public static final int OWNER_YOB = 1;
	
	//VEHICLE RELATED
	public static final int VEHICLEINFO = 1;
	public static final int REQ_VEHICLE_ARGS=3;
	public static final int VEHICLETYPE=0;
	public static final int VEHICLEPOWERSOURCE = 1;
	public static final int VEHICLEVAL = 2;
			
	private HW3Constants() { }
}
