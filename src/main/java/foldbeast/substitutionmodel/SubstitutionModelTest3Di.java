package foldbeast.substitutionmodel;


import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import beast.base.core.BEASTInterface;
import beast.base.core.Description;
import beast.base.core.Input;
import beast.base.core.Input.Validate;
import foldbeast.datatype.DataType3Di;
import beast.base.evolution.datatype.DataType;
import beast.base.evolution.tree.Node;
import beast.base.inference.util.InputUtil;
import beast.base.spec.evolution.substitutionmodel.EmpiricalSubstitutionModel;
import beast.base.spec.evolution.substitutionmodel.GeneralSubstitutionModel;
import beast.base.spec.inference.distribution.IntUniform;
import beast.base.spec.inference.distribution.ScalarDistribution;
import beast.base.spec.inference.parameter.IntScalarParam;
import beast.base.spec.domain.Int;
import beast.base.spec.evolution.substitutionmodel.BasicGeneralSubstitutionModel;

import beast.base.spec.type.BoolScalar;
import beast.base.spec.type.BoundUtils;
import beast.base.spec.type.IntScalar;


@Description("Substitution model that can average over a number of amino acid substitution models " +
		"as well as switch between the model's frequencies and external frequencies (as for example " +
		"empirical frequencies informed by an alignment).")
public class SubstitutionModelTest3Di extends GeneralSubstitutionModel {
	
	
	
	final public Input<BoolScalar> useExternalFreqsInput = new Input<>("useExternalFreqs", "if false, use substitution model frequencies otherwise use frequencies from frequencies input (e.g. empirical frequencies)", Validate.REQUIRED);
	
	final public Input<List<BasicGeneralSubstitutionModel>> substModelInput = new Input<>("model", "empicial amino acid substitution model", new ArrayList<>(), Validate.REQUIRED);
	final public Input<IntScalar<Int>> modelIndicatorInput = new Input<>("modelIndicator", "index of the model in list of models that is used for its rates and frequencies", Validate.REQUIRED);

	BoolScalar useExternalFreqs;
	IntScalar<Int> modelIndicator;
	List<BasicGeneralSubstitutionModel> models;
	
	public SubstitutionModelTest3Di() {
		ratesInput.setRule(Validate.OPTIONAL);
	}
	
	@Override
	public void initAndValidate() {
        frequencies = frequenciesInput.get();

		useExternalFreqs = useExternalFreqsInput.get();
		models = substModelInput.get();
		modelIndicator = modelIndicatorInput.get();
		

		
        updateMatrix = true;
        nrOfStates = frequencies.getFreqs().length;

        try {
			eigenSystem = createEigenSystem();
		} catch (SecurityException | ClassNotFoundException | InstantiationException | IllegalAccessException | IllegalArgumentException
				| InvocationTargetException e) {
			throw new IllegalArgumentException(e.getMessage());
		}
        //eigenSystem = new DefaultEigenSystem(m_nStates);

        rateMatrix = new double[nrOfStates][nrOfStates];
        relativeRates = new double[nrOfStates*(nrOfStates-1)];
        storedRelativeRates = new double[nrOfStates*(nrOfStates-1)];

	}
	
	
	@Override
	public void setupRelativeRates() {
		BasicGeneralSubstitutionModel model = models.get(modelIndicator.get());
		
    	if (model instanceof ScoreBasedSubstitutionModel) {
    		
    		ScoreBasedSubstitutionModel model2 = (ScoreBasedSubstitutionModel)model;
    		double[] empiricalRates = model2.getRelativeRates();
            System.arraycopy(empiricalRates, 0, relativeRates, 0, empiricalRates.length);
            
            
    	}else if (model instanceof EmpiricalSubstitutionModel) {
    		
    		EmpiricalSubstitutionModel model2 = (EmpiricalSubstitutionModel)model;
    		double[] empiricalRates = model2.getEmpericalRateValues();
            System.arraycopy(empiricalRates, 0, relativeRates, 0, empiricalRates.length);
            
    	}
		
		
    	
    }

	@Override
	public double[] getFrequencies() {
		if (useExternalFreqs.get()) {
			return super.getFrequencies();
		}
		BasicGeneralSubstitutionModel model = models.get(modelIndicator.get());
        return model.getFrequencies();
	}
	
	
    @Override
    public double[] getRateMatrix(Node node) {
    	
    	BasicGeneralSubstitutionModel model = models.get(modelIndicator.get());
    	if (model instanceof ScoreBasedSubstitutionModel) {
    		ScoreBasedSubstitutionModel model2 = (ScoreBasedSubstitutionModel)model;
    		return model2.setUpQMatrix();
    	}else if (model instanceof EmpiricalSubstitutionModel) {
    		
    		EmpiricalSubstitutionModel model2 = (EmpiricalSubstitutionModel)model;
    		return model2.getRateMatrix(node);
    	}
        return null;
    }	
	
	
	@Override
	public boolean canHandleDataType(DataType dataType) {
        return dataType instanceof DataType3Di;
	}
	
	@Override
	protected boolean requiresRecalculation() {
		
		if (InputUtil.isDirty(useExternalFreqsInput)) {
			updateMatrix = true;
			return true;
		}
		
		if (InputUtil.isDirty(modelIndicatorInput)) {
			updateMatrix = true;
			return true;
		}
		return super.requiresRecalculation();
	}

}
