from xml.etree import ElementTree as ET

resources_ele = ET.Element('resources')


def generate_dp_xml(px_2_dp_f):
    for i in range(0, 1921):
        dimen_ele = ET.SubElement(resources_ele, 'dimen', {'name': 'dimen_%d_px' % i})
        dimen_ele.text = '%fdp' % px_2_dp_f(i)

    tree = ET.ElementTree(resources_ele)
    tree.write('dp_dimens.xml')


def px_2_dp(px):
    return px * (160/180)

generate_dp_xml(px_2_dp)
