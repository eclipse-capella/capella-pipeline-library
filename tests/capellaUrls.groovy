// Run from the repository root with: groovy tests/capellaUrls.groovy
String command
String archive
int checks = 0
def binding = new Binding()
binding.setVariable('sh', { Map args ->
    command = args.script
    assert args.returnStdout
    return "<a href='${archive}'>${archive}</a>"
})
def capella = new GroovyShell(binding).parse(new File('vars/capella.groovy'))
[
    '2026.12.0': 'releases/2026.12.0',
    '7.2.0': 'releases/7.2.0',
    '6.0.0': 'releases/6.0.0',
    '6.1.0': 'releases/6.1.0',
    '5.2.0': 'releases/5.2.0-R20211130-125709',
    '1.4.2': 'releases/1.4.2-R20201014-090868',
    'master': 'nightly/master',
    'v7.x': 'nightly/v7.x'
].each { version, path ->
    String updates = "https://download.eclipse.org/capella/core/updates/${path}/"
    assert capella.getUpdateSiteURL(version) == updates
    assert capella.getTestUpdateSiteURL(version) == updates + 'org.polarsys.capella.test.site/'
    assert capella.getRCPUpdateSiteURL(version) == updates + 'org.polarsys.capella.rcp.site/'
    assert capella.getEGFUpdateSiteURL(version) == updates + 'org.polarsys.capella.egf.site/'
    checks += 4
    ['linux': 'linux-gtk-x86_64.tar.gz', 'win': 'win32-win32-x86_64.zip',
     'mac': 'macosx-cocoa-x86_64.tar.gz'].each { platform, suffix ->
        if (version.startsWith('1.') && platform == 'linux') suffix = 'linux-gtk-x86_64.zip'
        archive = "capella-7.2.0-${suffix}"
        String products = "https://download.eclipse.org/capella/core/products/${path}/"
        assert capella.getDownloadURL(version, platform, '') == products + archive
        assert command == "curl -ks ${products}"
        checks += 2
    }
}
println "Passed ${checks} URL assertions"
