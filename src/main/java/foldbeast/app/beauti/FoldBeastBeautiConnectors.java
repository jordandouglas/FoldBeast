package foldbeast.app.beauti;

import java.util.ArrayList;
import java.util.List;

import beast.base.core.BEASTInterface;
import beast.base.core.Log;
import beast.base.spec.domain.Int;
import beast.base.spec.inference.distribution.IntUniform;
import beast.base.spec.type.IntScalar;
import beast.base.spec.inference.parameter.IntScalarParam;
import beastfx.app.inputeditor.BeautiDoc;
import foldbeast.substitutionmodel.SubstitutionModelTest3Di;

/**
*
*/
public class FoldBeastBeautiConnectors {

    private static final String DISTR_PREFIX = "FoldBeast3Di_ModelIndicator_UniformPrior.s:";
    private static final String CLOCK_PREFIX = "OptimisedRelaxedClock";
    private static final String TREE_INPUT = "tree";

    private FoldBeastBeautiConnectors() {
    }

    /**
     * Make the tree list of every ORC rates sampler equal to exactly the tree that its clock model
     * uses. The clock model's own "tree" input is single-valued and is already re-pointed
     * correctly by the ordinary connect rules, so it is the source of truth.
     *
     * <p>Called by BEAUti on every pass over the template rules, so it must be idempotent
     * (it does nothing when the list is already right). BEAUti ignores exceptions thrown from
     * here without a trace, hence the explicit logging.</p>
     */
    public static void syncModelIndicatorDomain(BeautiDoc doc) {
        if (doc == null || doc.pluginmap == null) {
            return;
        }
        
        
        // Get the distribution
        for (BEASTInterface sampler : new ArrayList<>(doc.pluginmap.values())) {
            String samplerID = sampler.getID();
            
            
            
            
            if (samplerID == null || !samplerID.startsWith(DISTR_PREFIX)) {
                continue;
            }
            try {
            	
            	// Found the distribution
            	IntUniform distr = (IntUniform)sampler;
            	
            	
            	 // Get the number of models
                IntScalar<Int> modelIndicator = distr.paramInput.get();
                
	                if (modelIndicator instanceof BEASTInterface b) {
	                	
	                	
	                	for (BEASTInterface o : b.getOutputs()) {
	                		if (o instanceof SubstitutionModelTest3Di d) {
		    	    			
		    	    			int nmodels = d.substModelInput.get().size();
		    	    			
		    	    			
		    	    			System.out.println("syncModelIndicatorDomain setting number of models to " + nmodels + " for " + samplerID);
		    	    			
		    	    			
		    	    			// Set the range of the distribution to be the number of models, which will later affect the domain of the parameter
		    	    			distr.initByName("lower", new IntScalarParam<>(0, Int.INSTANCE), 
		    							 		 "upper", new IntScalarParam<>(nmodels-1, Int.INSTANCE));
		    	    			
	    	    			
	    	    		}
	    	    	}
                }
                
                
            	
            } catch (Exception e) {
                Log.warning.println("FoldBeast: could not sync domain of " +  samplerID +  ": " +  e);
            }
        }
        
        
        
       
        
        
    }
    
}
