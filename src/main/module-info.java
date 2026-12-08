open module foldbeast {
    requires beast.pkgmgmt;
    requires beast.base;
    requires static beast.fx;
    requires static bmodeltest;
    requires static org.apache.commons.math4.legacy;

    exports foldbeast.app.beauti;
    exports foldbeast.datatype;
    exports foldbeast.sitemodel;
    exports foldbeast.substitutionmodel;

    provides beast.base.core.BEASTInterface with


        foldbeast.datatype.DataType3Di,
        foldbeast.datatype.SecondaryStructure,

        foldbeast.substitutionmodel.NullModelDSSP,
        foldbeast.substitutionmodel.DSSPMatrix,

        foldbeast.substitutionmodel.FoldSeekSubstitutionMatrix,
        foldbeast.substitutionmodel.GHMatrixLLM,
        foldbeast.substitutionmodel.GHMatrixAF,
        foldbeast.substitutionmodel.PoissonModel3Di,
        foldbeast.substitutionmodel.ScoreBasedSubstitutionModel,
        foldbeast.substitutionmodel.SubstitutionModelTest3Di,
        foldbeast.substitutionmodel.SubstitutionModelTestDSSP,

        foldbeast.sitemodel.FoldBeastModelTestSiteModel,
        foldbeast.sitemodel.FoldBeastModelTestSiteModel3Di,
        foldbeast.sitemodel.FoldBeastModelTestSiteModelDSSP;

        
}


