/* Static dialog content for the CD ComputaBio homepage clone.
   Consumed by js/main.js — keeps the interaction engine free of long copy. */
(function () {
  'use strict';

  window.CD_MODAL_CONTENT = {
    about: {
      kicker: 'About CD ComputaBio',
      title: 'Dedicated to Computational Biology',
      html: `
        <p class="modal-text">CD ComputaBio is a reliable partner for pharmaceutical companies and research institutions worldwide. We combine high-performance computing, artificial intelligence and hands-on biological expertise to turn complex data into decision-ready evidence.</p>
        <p class="modal-text">From an initial target hypothesis to a candidate package, our scientists work as an extension of your R&amp;D team — designing the right in silico workflow, interpreting the results in context and helping you prepare for the next experimental milestone.</p>
        <ul class="modal-list">
          <li><strong>Expert Team:</strong> Ph.D. scientists with extensive experience in pharmaceutical R&amp;D and academic research.</li>
          <li><strong>Advanced Platform:</strong> GPU/CPU clusters and a comprehensive suite of commercial and open-source software.</li>
          <li><strong>Custom Solutions:</strong> Tailored strategies designed around your target, timeline and budget.</li>
        </ul>
        <p class="modal-note">10+ years of R&amp;D expertise · 1,000+ research projects delivered · 50+ scientific publications</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">Talk to Our Team</a>
          <button type="button" class="btn btn-ghost" data-modal-close>Close</button>
        </div>`
    },

    'case-1': {
      kicker: 'Case Study · Drug Discovery',
      title: 'Accelerating Drug Discovery: In Silico Identification and Stability Validation of Enzyme Inhibitors',
      html: `
        <figure class="modal-figure"><img src="assets/images/home-81.webp" alt="Enzyme inhibitor binding site and molecular surface visualization"></figure>
        <p class="modal-meta"><strong>Focus:</strong> Enzyme inhibitors · Virtual screening · Molecular dynamics · Alzheimer's disease &amp; type 2 diabetes</p>
        <p class="modal-text">This study demonstrates a high-efficiency workflow combining structure-based virtual screening and molecular dynamics simulations to identify novel enzyme inhibitors with superior binding stability.</p>
        <p class="modal-text">Candidate compounds were prioritized by predicted binding pose, interaction fingerprint and estimated binding free energy. Top hits were then evaluated across extended trajectories to confirm that key contacts remained stable under dynamic conditions.</p>
        <ul class="modal-list">
          <li>Structure preparation and binding-site characterization for the enzyme target.</li>
          <li>Hierarchical virtual screening to enrich chemically diverse, drug-like hits.</li>
          <li>MD simulation and MM/GBSA rescoring to validate stability of the top-ranked scaffolds.</li>
        </ul>
        <p class="modal-note">These findings provide a powerful computational framework for the rational design of potent enzyme antagonists. The full technical poster is being prepared — contact our team to request the detailed dataset and workflow report.</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">Request the Full Case Study</a>
          <button type="button" class="btn btn-ghost" data-modal-close>Close</button>
        </div>`
    },

    'case-2': {
      kicker: 'Case Study · Nanotechnology',
      title: 'In Silico Study on the Interaction Mechanism of Single-Walled Carbon Nanotubes (SWCNTs) with Biomolecules',
      html: `
        <figure class="modal-figure"><img src="assets/images/home-9.webp" alt="Single-walled carbon nanotube interaction with protein domains and RMSD plot"></figure>
        <p class="modal-meta"><strong>Focus:</strong> 100 ns molecular dynamics · MM/GBSA · Residue Interaction Network analysis</p>
        <p class="modal-text">We utilized 100 ns MD simulations, MM/GBSA calculations and Residue Interaction Network (RIN) analysis to reveal how single-walled carbon nanotubes embed into specific protein subdomains through strong hydrophobic interactions.</p>
        <p class="modal-text">Trajectory analysis showed that SWCNT binding significantly perturbs local structural stability. RIN comparison identified hub residues and communication pathways that were rewired upon nanotube association, offering a mechanistic view of nanomaterial–biomolecule compatibility.</p>
        <ul class="modal-list">
          <li>Atomistic models of SWCNTs with multiple biomolecular targets.</li>
          <li>Binding free-energy decomposition to pinpoint dominant hydrophobic contacts.</li>
          <li>Network-level analysis to connect local perturbations with global stability changes.</li>
        </ul>
        <p class="modal-note">The integrated MD + MM/GBSA + RIN workflow can be adapted to nanomaterials, biologics and small-molecule modalities.</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">Discuss a Similar Study</a>
          <button type="button" class="btn btn-ghost" data-modal-close>Close</button>
        </div>`
    },

    'news-1': {
      kicker: 'News Update · September 5, 2025',
      title: 'CD ComputaBio and AtomBeat Announce Strategic Partnership to Revolutionize Virtual Drug Design and Peptide Discovery',
      html: `
        <p class="modal-text">CD ComputaBio and AtomBeat have entered a strategic partnership to combine AtomBeat's generative molecular design platform with CD ComputaBio's validated computational biology and preclinical workflow capabilities.</p>
        <p class="modal-text">The collaboration is designed to shorten the design–make–test–analyze cycle for peptide and small-molecule programs. Joint teams will apply AI-driven design, physics-based simulation and developability assessment within a single, decision-oriented workflow.</p>
        <ul class="modal-list">
          <li>AI-guided design of therapeutic peptides with improved stability and selectivity.</li>
          <li>Rapid in silico triage of virtual libraries using docking, MD and ADMET prediction.</li>
          <li>Integrated reporting to help partners prioritize candidates for experimental validation.</li>
        </ul>
        <p class="modal-text">Both organizations will initially focus on oncology and metabolic disease programs, with additional therapeutic areas planned as the partnership expands.</p>
        <p class="modal-note">For partnership or media inquiries, contact <a href="mailto:info@computabio.com">info@computabio.com</a>.</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">Discuss a Partnership</a>
          <button type="button" class="btn btn-ghost" data-modal-close>Close</button>
        </div>`
    },

    'news-2': {
      kicker: 'News Update · October 3, 2025',
      title: 'CD ComputaBio and Insilicom Forge Strategic Alliance to Advance Preclinical Drug Development through Knowledge-Graph AI',
      html: `
        <p class="modal-text">CD ComputaBio and Insilicom have formed a strategic alliance to advance preclinical drug development by pairing knowledge-graph AI with multiscale computational modeling.</p>
        <p class="modal-text">The alliance brings together Insilicom's biomedical knowledge graph and reasoning technologies with CD ComputaBio's target discovery, molecular simulation and translational validation expertise. The goal is to make earlier, better-informed decisions about target relevance, mechanism of action and candidate risk.</p>
        <ul class="modal-list">
          <li>Knowledge-graph-driven target and biomarker prioritization.</li>
          <li>Context-aware interpretation of pathway and mechanism-of-action evidence.</li>
          <li>Computational validation through molecular modeling, dynamics and ADMET assessment.</li>
        </ul>
        <p class="modal-text">Initial pilot programs will focus on complex, multi-pathway indications where conventional target selection often carries high uncertainty.</p>
        <p class="modal-note">For partnership or media inquiries, contact <a href="mailto:info@computabio.com">info@computabio.com</a>.</p>
        <div class="modal-actions">
          <a class="btn btn-navy" href="#contact" data-scroll="contact">Discuss a Partnership</a>
          <button type="button" class="btn btn-ghost" data-modal-close>Close</button>
        </div>`
    }
  };
})();
