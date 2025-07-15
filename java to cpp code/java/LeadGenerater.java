import filter.EcgParameters;
import filter.Ecg_Filters;

public class LeadGenerater {
    // Global Variables
    private int dividparam = 300;
    private int minusparam = 120;
    private int addparam = 50;
    EcgParameters ecgp = new EcgParameters(800);
    Ecg_Filters ecgParametersLead1 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead2 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead3 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead4 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead5 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead6 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead7 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead8 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead9 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead10 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead11 = new Ecg_Filters(ecgp);
    Ecg_Filters ecgParametersLead12 = new Ecg_Filters(ecgp);

    public static void main(String[] args) {
        LeadGenerater lg = new LeadGenerater();
        
        // Test sample data
        //
        String testData = "A,8390282,8381502,8388197,8385430,8386067,8390207,8386866,8388733,@";
        lg.processLeadData(testData);
    }
    
    public void processLeadData(String data) {
        // Remove "A" character and "@" character
        String cleanedData = data.replace("A,", "").replace(",@", "");
        System.out.println("Cleaned data: " + cleanedData);
        
        // Split the data
        String[] test = cleanedData.split(",");
        
        if (test.length == 8) {
            String lead = "";
            Integer lead3;
            Integer avr, avl, avf;
            
            // Calculate lead3, avr, avl, avf
            lead3 = (Integer.parseInt(test[1].trim()) - Integer.parseInt(test[0].trim())) + 8388608;
            avr = -(Integer.parseInt(test[0].trim()) + Integer.parseInt(test[1].trim())) / 2;
            avl = (Integer.parseInt(test[0].trim()) - (Integer.parseInt(test[1].trim()) / 2));
            avf = (Integer.parseInt(test[1].trim()) - (Integer.parseInt(test[0].trim()) / 2));
            
            // Create lead string with 12 leads
            lead = lead + "" + test[0] + "," + test[1] + "," + lead3.toString() + "," + avr.toString() + "," + avl.toString() + "," + avf.toString() + "," + test[2] + "," + test[3] + "," + test[4] + "," + test[5] + "," + test[6] + "," + test[7];
            lead = lead.replaceAll("\\s+", "");
            
            System.out.println("Generated 12-lead data: " + lead);
            
            // Apply filters
            String[] strarray = lead.split(",");
            String str_final = ecgParametersLead1.highPassFilter(ecgParametersLead1.lowPassFilter(Double.parseDouble(strarray[0]))) + "," 
                            + ecgParametersLead2.highPassFilter(ecgParametersLead2.lowPassFilter(Double.parseDouble(strarray[1]))) + "," 
                            + ecgParametersLead3.highPassFilter(ecgParametersLead3.lowPassFilter(Double.parseDouble(strarray[2]))) + "," 
                            + ecgParametersLead4.highPassFilter(ecgParametersLead4.lowPassFilter(Double.parseDouble(strarray[3]))) + "," 
                            + ecgParametersLead5.highPassFilter(ecgParametersLead5.lowPassFilter(Double.parseDouble(strarray[4]))) + "," 
                            + ecgParametersLead6.highPassFilter(ecgParametersLead6.lowPassFilter(Double.parseDouble(strarray[5]))) + "," 
                            + ecgParametersLead7.highPassFilter(ecgParametersLead7.lowPassFilter(Double.parseDouble(strarray[6]))) + "," 
                            + ecgParametersLead8.highPassFilter(ecgParametersLead8.lowPassFilter(Double.parseDouble(strarray[7]))) + "," 
                            + ecgParametersLead9.highPassFilter(ecgParametersLead9.lowPassFilter(Double.parseDouble(strarray[8]))) + "," 
                            + ecgParametersLead10.highPassFilter(ecgParametersLead10.lowPassFilter(Double.parseDouble(strarray[9]))) + "," 
                            + ecgParametersLead11.highPassFilter(ecgParametersLead11.lowPassFilter(Double.parseDouble(strarray[10]))) + "," 
                            + ecgParametersLead12.highPassFilter(ecgParametersLead12.lowPassFilter(Double.parseDouble(strarray[11])));
            
            strarray = str_final.split(",");
               System.out.println("Without filtering: " + str_final);
            String _12Lead = sacl(strarray[0]) + "," + sacl(strarray[1]) + "," + sacl(strarray[2]) + ","
                           + sacl(strarray[3]) + "," + sacl(strarray[4]) + "," + sacl(strarray[5]) + ","
                           + sacl(strarray[6]) + "," + sacl(strarray[7]) + "," + sacl(strarray[8]) + ","
                           + sacl(strarray[9]) + "," + sacl(strarray[10]) + "," + sacl(strarray[11]);
            
            System.out.println("Final 12-lead processed data: " + _12Lead);
        } else {
            System.out.println("Error: Expected 8 data points after cleaning, got " + test.length);
        }
    }
    
    // Function sacl
    public double sacl(String val) {
        return (minusparam - Double.parseDouble(val)) / dividparam + addparam;
    }
}
