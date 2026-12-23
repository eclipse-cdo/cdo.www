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

const cdoBlog = "https://blog.esc-net.de/search/label/CDO";

additionalAside = `
  <div class="col-md-6">
    <aside class="cdo-blog-aside" aria-labelledby="cdo-blog-heading">
      <h4 id="cdo-blog-heading">Latest CDO Articles</h4>
      <ul id="cdo-blog-posts"></ul>
      <a class="cdo-blog-more" href="${cdoBlog}">All CDO articles on The Gordian &rarr;</a>
    </aside>
  </div>`;

document.addEventListener('DOMContentLoaded', loadCDOBlogPosts);

async function loadCDOBlogPosts() {
  const list = document.getElementById('cdo-blog-posts');
  if (!list) {
    return;
  }

  try {
    const response = await fetch(new URL('blog-posts/posts.json', base));
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }

    const posts = await response.json();
    const items = posts.slice(0, 5).map(post => {
      const url = new URL(post.url);
      if (url.protocol !== 'https:' || url.hostname !== 'blog.esc-net.de') {
        throw new Error('Invalid blog article URL');
      }

      const item = document.createElement('li');
      item.className = 'sideitem cdo-blog-post';

      const link = document.createElement('a');
      link.href = url.href;

      if (post.image && /^[a-f0-9]{64}\.(?:jpg|png|webp|gif)$/.test(post.image)) {
        const image = document.createElement('img');
        image.src = new URL(`blog-posts/${post.image}`, base).href;
        image.alt = '';
        image.loading = 'lazy';
        image.addEventListener('error', () => image.remove(), { once: true });
        link.append(image);
      }

      const title = document.createElement('span');
      title.textContent = post.title;
      link.append(title);
      item.append(link);
      return item;
    });

    list.replaceChildren(...items);
  } catch (error) {
    // The blog archive link remains available when the snapshot cannot be read.
    console.warn('Could not load CDO blog articles:', error);
  }
}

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
