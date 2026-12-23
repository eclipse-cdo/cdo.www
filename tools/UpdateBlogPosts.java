import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Refreshes the local snapshot of the five latest CDO articles on The Gordian.
 * Run through build.xml with a JDK (11 or newer); no external dependencies.
 * 
 * @author Eike Stepper
 */
public class UpdateBlogPosts
{
  private static final String BLOG_HOST = "blog.esc-net.de";

  private static final String IMAGE_HOST = "blogger.googleusercontent.com";

  private static final String FEED = "https://" + BLOG_HOST + "/feeds/posts/default/-/CDO?orderby=published&max-results=5";

  private static final String ATOM = "http://www.w3.org/2005/Atom";

  private static final String MEDIA = "http://search.yahoo.com/mrss/";

  private static final Map<String, String> IMAGE_TYPES = Map.of("image/jpeg", "jpg", "image/png", "png", "image/webp", "webp", "image/gif", "gif");

  public static void main(String[] args) throws Exception
  {
    Path directory = Path.of(args[0]);
    byte[] feed = download(FEED, BLOG_HOST, 5_000_000, null);
    List<Post> posts = parse(feed);
    Map<String, byte[]> images = new LinkedHashMap<>();

    for (Post post : posts)
    {
      if (post.thumbnail != null)
      {
        String url = post.thumbnail.replaceAll("(?<=/)s72(?:-[a-zA-Z0-9]+)*(?=/)|(?<==)s72(?:-[a-zA-Z0-9]+)*$", "w400-h225-c");
        String[] contentType = new String[1];
        byte[] data = download(url, IMAGE_HOST, 2_000_000, contentType);
        String extension = IMAGE_TYPES.get(contentType[0]);

        if (extension == null || data.length == 0)
        {
          throw new IOException("Unexpected image type: " + contentType[0]);
        }

        post.image = sha256(data) + "." + extension;
        images.put(post.image, data);
      }
    }

    // Only start changing the snapshot after all downloads have succeeded.
    Files.createDirectories(directory);
    
    for (Map.Entry<String, byte[]> image : images.entrySet())
    {
      writeIfChanged(directory.resolve(image.getKey()), image.getValue());
    }

    StringBuilder json = new StringBuilder("[\n");
    
    for (int i = 0; i < posts.size(); i++)
    {
      Post post = posts.get(i);
    
      if (i > 0)
      {
        json.append(",\n");
      }

      json.append("  {\n    \"title\": ").append(quote(post.title));
      json.append(",\n    \"url\": ").append(quote(post.url));

      if (post.image != null)
      {
        json.append(",\n    \"image\": ").append(quote(post.image));
      }

      json.append("\n  }");
    }

    json.append("\n]\n");
    writeIfChanged(directory.resolve("posts.json"), json.toString().getBytes(StandardCharsets.UTF_8));

    // Remove only obsolete generated thumbnails, never unrelated assets.
    try (var files = Files.list(directory))
    {
      for (Path file : (Iterable<Path>)files::iterator)
      {
        String name = file.getFileName().toString();

        if (name.matches("[a-f0-9]{64}\\.(jpg|png|webp|gif)") && !images.containsKey(name))
        {
          Files.delete(file);
        }
      }
    }

    System.out.println("Updated " + posts.size() + " CDO articles. Review the changes before committing.");
  }

  private static List<Post> parse(byte[] feed) throws Exception
  {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

    Element root = factory.newDocumentBuilder().parse(new ByteArrayInputStream(feed)).getDocumentElement();

    if (!ATOM.equals(root.getNamespaceURI()) || !"feed".equals(root.getLocalName()))
    {
      throw new IOException("Unexpected Atom feed");
    }

    List<Post> posts = new ArrayList<>();
    Set<String> seen = new HashSet<>();

    for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling())
    {
      if (!(node instanceof Element) || !ATOM.equals(node.getNamespaceURI()) || !"entry".equals(node.getLocalName()))
      {
        continue;
      }

      Post post = new Post();
      
      for (Node child = node.getFirstChild(); child != null; child = child.getNextSibling())
      {
        if (!(child instanceof Element))
        {
          continue;
        }

        Element element = (Element)child;
        String name = element.getLocalName();

        if (ATOM.equals(element.getNamespaceURI()))
        {
          switch (name)
          {
          case "title":
            post.title = element.getTextContent().strip();
            break;
            
          case "published":
            post.published = OffsetDateTime.parse(element.getTextContent());
            break;
            
          case "link":
            if ("alternate".equals(element.getAttribute("rel")))
            {
              post.url = element.getAttribute("href");
            }
            break;
            
          default:
            break;
          }
        }
        else if (MEDIA.equals(element.getNamespaceURI()) && "thumbnail".equals(name))
        {
          post.thumbnail = element.getAttribute("url");
        }
      }

      if (post.title == null || post.title.isEmpty() || post.published == null || post.url == null || !seen.add(post.url))
      {
        throw new IOException("Invalid or duplicate article");
      }

      validateURL(post.url, BLOG_HOST);
      posts.add(post);
    }

    if (posts.isEmpty() || posts.size() > 5)
    {
      throw new IOException("Unexpected article count: " + posts.size());
    }

    posts.sort(Comparator.comparing((Post post) -> post.published.toInstant()).reversed());
    return posts;
  }

  private static URI validateURL(String url, String host) throws IOException
  {
    URI uri = URI.create(url);

    if (!"https".equals(uri.getScheme()) || !host.equals(uri.getHost()) || uri.getRawUserInfo() != null
        || (uri.getPort() != -1 && uri.getPort() != 443))
    {
      throw new IOException("Unexpected URL: " + url);
    }

    return uri;
  }

  private static byte[] download(String url, String host, int limit, String[] contentType) throws IOException
  {
    HttpURLConnection connection = (HttpURLConnection)validateURL(url, host).toURL().openConnection();
    connection.setInstanceFollowRedirects(false);
    connection.setConnectTimeout(30_000);
    connection.setReadTimeout(30_000);
    connection.setRequestProperty("User-Agent", "Eclipse-CDO-Blog-Snapshot/1.0");

    try
    {
      int status = connection.getResponseCode();

      if (status != 200)
      {
        throw new IOException("HTTP " + status + " for " + url);
      }

      if (contentType != null)
      {
        String type = connection.getContentType();
        contentType[0] = type == null ? "" : type.split(";", 2)[0].trim();
      }

      try (var input = connection.getInputStream())
      {
        byte[] data = input.readNBytes(limit + 1);

        if (data.length > limit)
        {
          throw new IOException("Response exceeds size limit: " + url);
        }

        return data;
      }
    }
    finally
    {
      connection.disconnect();
    }
  }

  private static String sha256(byte[] data) throws Exception
  {
    byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
    StringBuilder result = new StringBuilder();

    for (byte value : digest)
    {
      result.append(Character.forDigit((value >> 4) & 15, 16));
      result.append(Character.forDigit(value & 15, 16));
    }

    return result.toString();
  }

  private static String quote(String value)
  {
    StringBuilder result = new StringBuilder("\"");

    for (int i = 0; i < value.length(); i++)
    {
      char c = value.charAt(i);

      if (c == '"' || c == '\\')
      {
        result.append('\\').append(c);
      }
      else if (c < 32)
      {
        result.append(String.format("\\u%04x", (int)c));
      }
      else
      {
        result.append(c);
      }
    }

    return result.append('"').toString();
  }

  private static void writeIfChanged(Path path, byte[] bytes) throws IOException
  {
    if (Files.exists(path) && Arrays.equals(Files.readAllBytes(path), bytes))
    {
      return;
    }

    Path temporary = Files.createTempFile(path.getParent(), ".blog-", ".tmp");

    try
    {
      Files.write(temporary, bytes);

      try
      {
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
      }
      catch (AtomicMoveNotSupportedException ex)
      {
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
      }
    }
    finally
    {
      Files.deleteIfExists(temporary);
    }
  }

  /**
   * @author Eike Stepper
   */
  private static final class Post
  {
    public String title;

    public String url;

    public OffsetDateTime published;

    public String thumbnail;

    public String image;
  }
}
