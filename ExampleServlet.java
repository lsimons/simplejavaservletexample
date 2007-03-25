/*
Configuration goes roughly as follows:

web.xml
-------
<web-app>
    <display-name>Example servlet Foo</display-name>

    <servlet>
        <servlet-name>example</servlet-name>
        <description>Main input/output servlet</description>
        <servlet-class>ExampleServlet</servlet-class>
    </servlet>

    <servlet-mapping>
        <servlet-name>example</servlet-name>
        <url-pattern>/example/*</url-pattern>
    </servlet-mapping>
</web-app>

foo.properties
--------------
foo.username = foo
foo.password = changethis

*/
public class ExampleServlet extends HttpServlet
{
    private final static Log logger = LogFactory.getLog(ExampleServlet.class);

    private FooFactory fooFactory;
    private Bar handler;
    
    private final static Map<String,String> DEFAULT_PARAMETERS = new HashMap<String,String>();
    static {
        DEFAULT_PARAMETERS.put("type", "rss");
    }

    @Override
    public void init(final ServletConfig servletConfig)
            throws ServletException {
        super.init(servletConfig);
        wireProperties(servletConfig);
    }

    protected void wireProperties(final ServletConfig config)
            throws ServletException {
        final BasicDataSource dataSource = new BasicDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl("jdbc:postgresql://localhost/foo");

        final FooConfiguration fooConfiguration = new FooConfiguration();
        fooConfiguration.setConfigurationStream(
                this.getClass().getResourceAsStream("/foo.properties"));
        
        dataSource.setUsername(fooConfiguration.getUsername());
        dataSource.setPassword(fooConfiguration.getPassword());
        
        final FooFactory f = new FooFactory();
        f.setDataSource(dataSource);
        f.setConfiguration(fooConfiguration);
        fooFactory = f;
        
        handler = new BarImpl();
    }

    protected void doGet(final HttpServletRequest httpServletRequest,
            final HttpServletResponse httpServletResponse)
            throws ServletException, IOException {
        // parse query string variables...
        final String type = getParameter("type", httpServletRequest);

        // the path part of the url...
        final String pathInfo = httpServletRequest.getPathInfo();

        // dispatch to the handler based on parsing the path...
        final String baseResource;
        final String format;
        final Foo foo = fooFactory.getInstance();
        try {
            Matcher m;
            if( (m=Pattern.compile("^/([a-z0-9]+).([a-z0-9]+)?$")
                   .matcher(pathInfo)).matches() ) {
                baseResource = m.group(1);
                format = m.group(2);
                logger.info("Base: " + baseResource);
                handler.doGetAll(baseResource, format, type,
                        foo, httpServletRequest, httpServletResponse);
            } else if( (m=Pattern.compile("^/([a-z0-9]+)-([a-z0-9]+).([a-z0-9]+)?$")
                          .matcher(pathInfo)).matches() ) {
                baseResource = m.group(1);
                format = m.group(2);
                logger.info("Base: " + baseResource);
                final String specificResource = m.group(3);
                handler.doGetOne(baseResource, specificResource, format, type,
                        foo, httpServletRequest, httpServletResponse);
            } else {
                throw new ServletException(
                        "Unsupported URL pattern: " + pathInfo);
            }
        } finally {
            try {
                fooFactory.release();
            } catch(Exception e) {
                logger.warn("Error releasing Foo instance back to factory", e);
            }
        }
    }
    
    private String getParameter(final String name,
            final HttpServletRequest httpServletRequest)
            throws ServletException {
        /* anti-XSS support goes here, see
           http://www.owasp.org/index.php/
             How_to_add_validation_logic_to_HttpServletRequest */
        throw new ServletException("TODO: copy OWASP code here " +
                "so that this method is safe...make sure to " +
                "leverate DEFAULT_PARAMETERS for the defaults...");
    }
}
