const base = new URL(".", document.currentScript.src).href;

logo = `${base}images/banner.jpg`;
home = `${base}index.html`;

defaultBreadcrumb = toElements(`
  <a href="https://eclipseide.org/">Eclipse</a>
  <a href="https://eclipseide.org/projects/">Projects</a>
  <a href="https://eclipse.dev/modeling/">Modeling</a>
  <a href="https://eclipse.dev/emf/">EMF</a>
`);

defaultAside = toElements(`
<a href="${base}" class="separator"><i class='fa fa-cube'></i> Home</a>
<a href="https://download.eclipse.org/modeling/emf/cdo/updates/documentation.html">Documentation</a>
<a href="https://download.eclipse.org/modeling/emf/cdo/updates/downloads.html">Downloads</a>
<a href="https://download.eclipse.org/modeling/emf/cdo/updates/all-relnotes.html">Release Notes</a>
<a href="https://projects.eclipse.org/projects/modeling.cdo">Project Info</a>
<a target="_out" href="https://github.com/eclipse-cdo/cdo/discussions">Ask a Question</a>
<a target="_out" href="https://github.com/eclipse-cdo/cdo/issues">Report a Problem</a>
<a target="_out" href="https://esc-net.de">Get Professional Support</a>
<a href="net4j">Net4j Signaling Platform</a>
`);

additionalAside = `
  <div class="col-md-6">
    <aside>
      <ul class="ul-left-nav">
        <div style="padding-top: 1.5em; padding-left: 1.5em;">
          <div class="sideitem">
            <h6>Brand New:</h6>
            <p align="center">
              <h4>Touchdown!</h4>
              <h5>Eclipse CDO and Net4j Have Landed on Maven Central</h5>
              <a target="_out" href="https://thegordian.blogspot.com/2026/11/touchdown-eclipse-cdo-and-net4j-have.html">
                <img src="https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEgTGNMQ6-Bs5ucmOYIjepaC13g7COo5IAq5styXEUEQpTAEEBNzfh5jOg7sBWKG3cFxsJcFY8sVPjLqcn3cUEqRuCcvWzanJOZt9tduJcdGGKh3crE-DSd-IUTf17aveHxzjU26NT88EGMJdXc_CK9eWk0LswvrpsPkFWWHCbpTRcGoEKmB3GX4XXKHW3w/w400-h225/Astronaut%20mit%20CDO-Flagge%20auf%20dem%20Mond.png" width="160" />
              </a>
            </p>
          </div>
        </div>
      </ul>
    </aside>
  </div>
  <div class="col-md-6">
    <aside>
      <ul class="ul-left-nav">
        <div style="padding-top: 1.5em; padding-left: 1.5em;">
          <div class="sideitem">
            <p align="center">
              <h4>CDO 4.36</h4>
              <h5>Safer Transactions, Faster Persistence, Stronger Foundations</h5>
              <a target="_out" href="https://thegordian.blogspot.com/2026/09/cdo-436-safer-transactions-faster.html">
                <img src="https://blogger.googleusercontent.com/img/a/AVvXsEg4Xlq0zvtvsj5MQv0ulPXIXSTD1zeth_0o1zDJjkyhBcn35br-V9NXKqs9niXHJDYjbi1FbiNyvNmaR0WMldGJLVWDoG3GK-nnKnralfWngLSxtphg3iBsRlkAzX4cfZWguEHmjCDGmrswCJkeoVlBKsBSfflUQKf82L8HhyczLqC1bM3-KMb6Cx_YTaU=w400-h221" width="160" />
              </a>
            </p>
          </div>
        </div>
      </ul>
    </aside>
  </div>
  <div class="col-md-6">
    <aside>
      <ul class="ul-left-nav">
        <div style="padding-top: 1.5em; padding-left: 1.5em;">
          <div class="sideitem">
            <p align="center">
              <h4>Model Evolution Support</h4>
              <h5>Santa came early this year!</h5>
              <a target="_out" href="https://thegordian.blogspot.com/2025/12/model-evolution-support-santa-came.html">
                <img src="${base}images/campaign/ModelEvolutionBlog.png" width="160" />
              </a>
            </p>
          </div>
        </div>
      </ul>
    </aside>
  </div>`;

function toggle(elementId) {
  var element = document.getElementById(elementId);
  if (element !== null) {
    var wasCollapsed = element.style.display === 'none';
    element.style.display = wasCollapsed ? 'block' : 'none';
    var image = document.getElementById('img_' + elementId);
    if (image !== null) {
      image.src = wasCollapsed ? 'https://eclipse.dev/cdo/images/collapse.gif' : 'https://eclipse.dev/cdo/images/expand.gif';
    }
  }
}
