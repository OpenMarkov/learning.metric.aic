/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.learning.metric.aic;


import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.action.AddLinkEdit;
import org.openmarkov.core.action.InvertLinkEdit;
import org.openmarkov.core.action.PNESupport;
import org.openmarkov.core.action.RemoveLinkEdit;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.exception.ProbNodeNotFoundException;
import org.openmarkov.core.learning.io.CaseDatabase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.learning.io.ElviraDataBaseIO;


public class AICMetricTest {
	
	ProbNet probNet;
	
	AICMetric metric;
	
	private PNESupport pNESupport;
	
	private String dbFilename = "/learnTestDataBase.dbc";
	
	private final double maxError = 1E-6;
	
	@Before
	public void setUp() throws Exception {
		
		ElviraDataBaseIO databaseIO = new ElviraDataBaseIO ();
		CaseDatabase database = databaseIO.load(getClass().getResource (dbFilename).getFile ());
        probNet = database.getProbNet ();

        ArrayList<Integer> variableIndex = new ArrayList<Integer>();
        for (int i = 0; i < probNet.getNumNodes(); i++){
        	variableIndex.add(new Integer(i));
        }
        
        metric = new AICMetric();
        metric.init (probNet, database.getCases());
        
        if (pNESupport == null) {
            this.pNESupport = new PNESupport(probNet, false);
        }
        pNESupport.addUndoableEditListener(metric);
	}

	@Test
	public void testScores() {
		double score = metric.score();
		assertEquals(score, -3987.22537135, maxError);
	}

	@Test
	public void testScoreLinkAdded() throws NotEnoughMemoryException, 
			ProbNodeNotFoundException {
		AddLinkEdit edition = new AddLinkEdit(probNet, 
				probNet.getVariable("E"), probNet.getVariable("D"), true);
		double score = metric.score(edition);
		assertEquals(score, 259.68843349, maxError);
	}

	@Test
	public void testScoreLinkInverted() throws Exception {
		AddLinkEdit auxiliarEdition = new AddLinkEdit(probNet,
				probNet.getVariable("E"), probNet.getVariable("D"), true);

		pNESupport.announceEdit(auxiliarEdition);
        pNESupport.doEdit(auxiliarEdition);
        
		InvertLinkEdit edition = new InvertLinkEdit(probNet, 
				probNet.getVariable("E"), probNet.getVariable("D"), true);
		double score = metric.score(edition);
		assertEquals(score, 1.1368683e-13, maxError);
	}
	
	@Test
	public void testScoreLinkRemoved() throws Exception {
		AddLinkEdit auxiliarEdition = new AddLinkEdit(probNet, 
				probNet.getVariable("D"), probNet.getVariable("E"), true);
		
		pNESupport.announceEdit(auxiliarEdition);
        pNESupport.doEdit(auxiliarEdition);
        
		RemoveLinkEdit edition = new RemoveLinkEdit(probNet, 
				probNet.getVariable("D"), probNet.getVariable("E"), true);
		double score = metric.score(edition);
		assertEquals(score, -259.68843349, maxError);
	}
}
